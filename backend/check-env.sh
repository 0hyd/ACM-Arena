#!/bin/sh
set -eu
cd "$(dirname "$0")"

# Homebrew 的 Maven 可能自带不同版本的 Java。只切换当前检查进程。
if [ "$(uname -s)" = Darwin ]; then
    JAVA_HOME=$(/usr/libexec/java_home -F -v 17)
    export JAVA_HOME
fi

mvn --version
exec mvn -B -ntp verify
