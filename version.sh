#!/bin/bash
# SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
# SPDX-License-Identifier: MIT

#
# Version script for Jenkins Script Library Docker image
#

VERSION=$(cat /var/jenkins_library/VERSION 2>/dev/null || echo "unknown")
# The image has no jenkins command; the WAR file reports its own version.
JENKINS_VERSION=$(java -jar /usr/share/jenkins/jenkins.war --version)
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')

echo "Jenkins Script Library version: $VERSION"
echo "Jenkins version: $JENKINS_VERSION"
echo "Java version: $JAVA_VERSION"
# Pipelines and the Script Console use the Groovy that ships with Jenkins.
GROOVY_VERSION=$(unzip -l /usr/share/jenkins/jenkins.war | sed -n 's/.*groovy-all-\(.*\)\.jar$/\1/p')
echo "Groovy version: $GROOVY_VERSION"
