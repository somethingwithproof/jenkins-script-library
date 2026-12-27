# SPDX-FileCopyrightText: 2025-2026 Thomas Vincent <thomasvincent@gmail.com>
# SPDX-License-Identifier: MIT

# Jenkins Script Library Development and Testing Image
#
# This Dockerfile creates an environment for developing and testing the Jenkins
# Script Library. The library is built with ./gradlew on the host, not in this image.
#
# Build: docker build -t jenkins-script-library:latest .
# Run:   docker run -d -p 8080:8080 -p 50000:50000 --name jenkins-script-library jenkins-script-library:latest

FROM jenkins/jenkins:2.580.3-lts-jdk25

LABEL maintainer="Thomas Vincent"
LABEL description="Jenkins Script Library Dev Environment"

USER root

# Install tools
RUN apt-get update && apt-get install -y --no-install-recommends \
        curl \
        git \
        jq \
        unzip \
    && rm -rf /var/lib/apt/lists/*

# Copy source library
COPY --chown=jenkins:jenkins . /var/jenkins_library

# Entrypoint script
COPY --chown=jenkins:jenkins docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod +x /usr/local/bin/docker-entrypoint.sh

# Version script
COPY --chown=jenkins:jenkins version.sh /usr/local/bin/version.sh
RUN chmod +x /usr/local/bin/version.sh

USER jenkins

# Install essential Jenkins plugins
RUN jenkins-plugin-cli --plugins \
        credentials \
        git \
        workflow-aggregator \
        pipeline-groovy-lib \
        groovy \
        script-security \
        matrix-auth \
        cloudbees-folder

# Entrypoint
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]

CMD ["jenkins"]
