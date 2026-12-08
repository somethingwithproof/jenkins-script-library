// SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
// SPDX-License-Identifier: MIT

package com.github.thomasvincent.jenkinsscripts.jobs

/**
 * Represents a job archive.
 */
class JobArchive {
    String jobName
    String archivePath
    Date timestamp
    String reason
    Map<String, String> metadata
}
