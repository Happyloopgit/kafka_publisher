#!/bin/sh

#
# Gradle start up script for POSIX
#

# Attempt to set APP_HOME
PRG="$0"
while [ -h "$PRG" ] ; do
    ls=`ls -ld "$PRG"`
    link=`expr "$ls" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=`dirname "$PRG"`/"$link"
    fi
done
SAVED="`pwd`"
cd "`dirname \"$PRG\"`/" >/dev/null
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null

# Add default JVM options here
DEFAULT_JVM_OPTS="-Xmx64m -Xms64m"

# Determine the Java command to use
# Check common locations for Java on macOS
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
elif [ -x "/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/java" ]; then
    # Android Studio bundled JDK
    JAVACMD="/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/java"
elif [ -x "/opt/homebrew/opt/openjdk@17/bin/java" ]; then
    # Homebrew Java 17
    JAVACMD="/opt/homebrew/opt/openjdk@17/bin/java"
elif [ -x "/opt/homebrew/opt/openjdk/bin/java" ]; then
    # Homebrew Java (latest)
    JAVACMD="/opt/homebrew/opt/openjdk/bin/java"
elif command -v java > /dev/null 2>&1; then
    JAVACMD="java"
else
    echo "ERROR: Cannot find Java. Please set JAVA_HOME or install Java."
    exit 1
fi

echo "Using Java: $JAVACMD"

# Setup classpath
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

# Download gradle wrapper jar if it doesn't exist
if [ ! -f "$WRAPPER_JAR" ]; then
    echo "Downloading Gradle Wrapper JAR..."
    mkdir -p "$APP_HOME/gradle/wrapper"

    if command -v curl > /dev/null 2>&1 ; then
        curl -fsSL -o "$WRAPPER_JAR" "https://github.com/gradle/gradle/raw/v8.5.0/gradle/wrapper/gradle-wrapper.jar"
    elif command -v wget > /dev/null 2>&1 ; then
        wget -q -O "$WRAPPER_JAR" "https://github.com/gradle/gradle/raw/v8.5.0/gradle/wrapper/gradle-wrapper.jar"
    else
        echo "ERROR: Neither curl nor wget found."
        exit 1
    fi
fi

# Execute Gradle
exec "$JAVACMD" $DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS \
    -classpath "$WRAPPER_JAR" \
    org.gradle.wrapper.GradleWrapperMain "$@"
