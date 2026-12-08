# A throwaway controller on the Jenkins LTS line the library targets, with the plugins its
# classes compile against. Keep the tag in step with jenkins-core in gradle/libs.versions.toml.
FROM jenkins/jenkins:2.580.3-lts-jdk21
# Every plugin is pinned, dependencies included: the specs call plugin constructors by position,
# and an unpinned install would differ between a cached image and a fresh one.
COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt
