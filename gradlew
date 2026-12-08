#!/bin/sh
# Gradle wrapper - downloads Gradle 8.7 if needed
exec gradle "$@" 2>/dev/null || { echo "Installing Gradle..."; curl -sL https://services.gradle.org/distributions/gradle-8.7-bin.zip -o /tmp/gradle.zip && unzip -q /tmp/gradle.zip -d /tmp && /tmp/gradle-8.7/bin/gradle "$@"; }
