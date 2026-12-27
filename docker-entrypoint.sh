#!/bin/bash
# SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
# SPDX-License-Identifier: MIT

#
# Docker entrypoint script for Jenkins Script Library
#
# This script starts Jenkins, or prints versions for --version. It does not
# register the script library; see "Installation" in README.md.

set -e

# Handle version request
if [ "$1" = "--version" ]; then
  exec /usr/local/bin/version.sh
fi

# The image's default command is the word "jenkins". jenkins.sh would run it as a
# command, and there is no jenkins binary.
if [ "$1" = "jenkins" ]; then
  shift
fi

exec /usr/local/bin/jenkins.sh "$@"
