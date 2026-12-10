# SPDX-FileCopyrightText: 2026 Thomas Vincent
# SPDX-License-Identifier: MIT
import importlib.util
from pathlib import Path
import unittest

SOURCE = Path(__file__).resolve().parents[3] / 'scripts/update_jenkins_plugins.py'
spec = importlib.util.spec_from_file_location('update_jenkins_plugins', SOURCE)
updater = importlib.util.module_from_spec(spec)
spec.loader.exec_module(updater)

PLUGINS = {
    'git': {'version': '5.11.1', 'gav': 'org.jenkins-ci.plugins:git:5.11.1',
            'dependencies': [{'name': 'scm-api', 'optional': False},
                             {'name': 'mailer', 'optional': True}]},
    'scm-api': {'version': '704.v3ce5c542825a_', 'gav': 'org.jenkins-ci.plugins:scm-api:704.v3ce5c542825a_',
                'dependencies': [{'name': 'structs', 'optional': False}]},
    'structs': {'version': '362.va_b_695ef4fdf9', 'gav': 'org.jenkins-ci.plugins:structs:362.va_b_695ef4fdf9',
                'dependencies': []},
    'mailer': {'version': '525.v2458b_d8a_1a_71', 'gav': 'org.jenkins-ci.plugins:mailer:525.v2458b_d8a_1a_71',
               'dependencies': []},
    'asm-api': {'version': '9.9-1.v1', 'gav': 'io.jenkins.plugins:asm-api:9.9-1.v1', 'dependencies': []},
}


class UpdateTests(unittest.TestCase):
    def test_updates_versions_and_adds_required_dependencies_in_sorted_order(self):
        text = '# header\norg.jenkins-ci.plugins:git:5.11.0\n'
        new_text, changes = updater.update(text, 'gav', PLUGINS)
        self.assertEqual(new_text, '# header\n'
                                   'org.jenkins-ci.plugins:git:5.11.1\n'
                                   'org.jenkins-ci.plugins:scm-api:704.v3ce5c542825a_\n'
                                   'org.jenkins-ci.plugins:structs:362.va_b_695ef4fdf9\n')
        self.assertIn('git: 5.11.0 -> 5.11.1', changes)
        self.assertIn('scm-api: added at 704.v3ce5c542825a_ (required by git)', changes)
        self.assertNotIn('mailer', new_text, 'optional dependencies are not added')

    def test_name_format_has_no_group(self):
        new_text, _ = updater.update('structs:300.v1\n', 'name', PLUGINS)
        self.assertEqual(new_text, 'structs:362.va_b_695ef4fdf9\n')

    def test_gav_format_keeps_each_plugin_group(self):
        new_text, _ = updater.update('io.jenkins.plugins:asm-api:9.8-1.v1\n', 'gav', PLUGINS)
        self.assertEqual(new_text, 'io.jenkins.plugins:asm-api:9.9-1.v1\n')

    def test_up_to_date_manifest_is_unchanged(self):
        text = ('org.jenkins-ci.plugins:git:5.11.1\n'
                'org.jenkins-ci.plugins:scm-api:704.v3ce5c542825a_\n'
                'org.jenkins-ci.plugins:structs:362.va_b_695ef4fdf9\n')
        new_text, changes = updater.update(text, 'gav', PLUGINS)
        self.assertEqual(new_text, text)
        self.assertEqual(changes, [])

    def test_never_downgrades_and_keeps_unknown_plugins(self):
        text = 'git:6.0.0\nprivate-plugin:1.0\n'
        new_text, changes = updater.update(text, 'name', PLUGINS)
        self.assertIn('git:6.0.0', new_text)
        self.assertIn('private-plugin:1.0', new_text)
        self.assertIn('private-plugin: not in the update center, left at 1.0', changes)

    def test_unsorted_manifest_keeps_its_order_and_appends_additions(self):
        new_text, _ = updater.update('structs:362.va_b_695ef4fdf9\ngit:5.11.1\n', 'name', PLUGINS)
        self.assertEqual(new_text.splitlines(), ['structs:362.va_b_695ef4fdf9', 'git:5.11.1',
                                                 'scm-api:704.v3ce5c542825a_'])

    def test_rejects_malformed_entries_and_comments_between_entries(self):
        with self.assertRaises(ValueError):
            updater.update('git\n', 'name', PLUGINS)
        with self.assertRaises(ValueError):
            updater.update('git:5.11.1\n# late comment\n', 'name', PLUGINS)

    def test_version_key_separates_upstream_release_from_build_number(self):
        self.assertEqual(updater.version_key('4.5.14-269.vfa_2321039a_83'), ((4, 5, 14), (269,)))
        self.assertEqual(updater.version_key('1521.v1e4763284417'), ((1521,), ()))

    def test_extra_upstream_component_is_not_compared_with_a_build_number(self):
        key = updater.version_key
        self.assertLess(key('2.30.1.86-305.vabc'), key('2.30.1.86.2-310.vdef'))
        self.assertLess(key('4.5.14-269.vfa'), key('4.5.14.1-100.vab'))
        self.assertLess(key('2.30.1.86.2-310.v4655f6742752'), key('2.30.1.87-312.v7904f076cdfd'))

    def test_reports_a_pin_newer_than_the_update_center(self):
        new_text, changes = updater.update('git:6.0.0\n', 'name', PLUGINS)
        self.assertEqual(new_text, 'git:6.0.0\nscm-api:704.v3ce5c542825a_\nstructs:362.va_b_695ef4fdf9\n')
        self.assertIn("git: pinned 6.0.0 is newer than the update center's 5.11.1, left as is", changes)

    def test_reports_a_required_dependency_missing_from_the_update_center(self):
        plugins = dict(PLUGINS, solo={'version': '2.0', 'gav': 'org.example:solo:2.0',
                                      'dependencies': [{'name': 'gone', 'optional': False}]})
        new_text, changes = updater.update('solo:2.0\n', 'name', plugins)
        self.assertEqual(new_text, 'solo:2.0\n')
        self.assertIn('gone: required by solo but not in the update center, not added', changes)

    def test_gav_manifest_sorted_by_plugin_name_across_groups_stays_sorted(self):
        plugins = dict(PLUGINS, **{
            'apache-api': {'version': '2.0', 'gav': 'org.jenkins-ci.plugins:apache-api:2.0',
                           'dependencies': [{'name': 'asm-api', 'optional': False}]}})
        text = 'org.jenkins-ci.plugins:apache-api:2.0\norg.jenkins-ci.plugins:structs:362.va_b_695ef4fdf9\n'
        new_text, _ = updater.update(text, 'gav', plugins)
        self.assertEqual(new_text.splitlines(), ['org.jenkins-ci.plugins:apache-api:2.0',
                                                 'io.jenkins.plugins:asm-api:9.9-1.v1',
                                                 'org.jenkins-ci.plugins:structs:362.va_b_695ef4fdf9'])

    def test_sort_order_follows_name_and_version_text(self):
        plugins = dict(PLUGINS, **{
            'credentials': {'version': '1522.v3', 'gav': 'x:credentials:1522.v3', 'dependencies': []},
            'credentials-binding': {'version': '700.v1', 'gav': 'x:credentials-binding:700.v1',
                                    'dependencies': [{'name': 'structs', 'optional': False}]}})
        text = 'credentials-binding:700.v1\ncredentials:1522.v3\n'
        new_text, _ = updater.update(text, 'name', plugins)
        self.assertEqual(new_text.splitlines(), ['credentials-binding:700.v1', 'credentials:1522.v3',
                                                 'structs:362.va_b_695ef4fdf9'])


if __name__ == '__main__':
    unittest.main()
