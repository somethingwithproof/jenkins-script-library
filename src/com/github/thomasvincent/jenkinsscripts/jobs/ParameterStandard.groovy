// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

/**
 * Standard for a parameter.
 */
class ParameterStandard {
    String name
    String type
    String description
    Object defaultValue
    Map additionalProps = [:]
}
