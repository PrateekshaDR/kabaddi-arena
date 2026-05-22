#!/bin/sh
#
# Copyright 2015 the original author or authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

##############################################################################
#
#   Gradle start up script for POSIX systems
#
##############################################################################

# Attempt to set APP_HOME
# Resolve links: $0 may be a link
APP_HOME=$( cd "${APP_HOME:-./}" && pwd -P ) || exit

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Find java
findJava() {
    if [ -n "$JAVA_HOME" ] ; then
        if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
            # IBM's JDK on AIX uses strange locations for the executables
            JAVACMD="$JAVA_HOME/jre/sh/java"
        else
            JAVACMD="$JAVA_HOME/bin/java"
        fi
        if [ ! -x "$JAVACMD" ] ; then
            die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
        fi
    else
        JAVACMD="java"
        which java >/dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
}

# Increase the maximum file descriptors if we can
MAX_FD_LIMIT=$( ulimit -H -n ) 2>/dev/null
if [ $? -eq 0 ] ; then
    if [ "$MAX_FD_LIMIT" != "unlimited" ] ; then
        ulimit -n $MAX_FD_LIMIT
    fi
fi

# For Darwin, add options to specify how the application appears in the dock
if [ "$( uname )" = "Darwin" ] ; then
    GRADLE_OPTS="$GRADLE_OPTS \"-Xdock:name=$( basename "$0" )\" \"-Xdock:icon=$( dirname "$0" )/media/gradle.icns\""
fi

# For Cygwin or MSYS, switch paths to Windows format
if [ "$cygwin" = "true" -o "$msys" = "true" ] ; then
    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )
    CLASSPATH=$( cygpath --path --mixed "$CLASSPATH" )
    JAVACMD=$( cygpath --unix "$JAVACMD" )

    # We build the pattern for arguments to be converted via cygpath
    ROOTDIRSRAW=$( find / -maxdepth 1 -mindepth 1 -type d 2>/dev/null )
    SEP=""
    for dir in $ROOTDIRSRAW ; do
        ROOTDIRS="$ROOTDIRS$SEP$dir"
        SEP="|"
    done
    OURCYGPATTERN="(^($ROOTDIRS))"
    # Add a user-defined pattern to the cygpath arguments
    if [ "$GRADLE_CYGPATTERN" != "" ] ; then
        OURCYGPATTERN="$OURCYGPATTERN|($GRADLE_CYGPATTERN)"
    fi
    # Remove leading and trailing double quotes from the pattern
    OURCYGPATTERN=$( echo $OURCYGPATTERN | sed 's/^"//' | sed 's/"$//' )
    export OURCYGPATTERN
    GRADLE_OPTS="$GRADLE_OPTS -Dorg.gradle.cygwinUseCygpath=true"
fi

# Escape application args
save () {
    for i do printf %s\\n "$i" | sed "s/'/'\\\\''/g;1s/^/'/;\$s/\$/' \\\\/" ; done
    echo " "
}
APP_ARGS=$( save "$@" )

# Collect all arguments for the java command, following the shell quoting and
# quoting escape rules
eval set -- "$APP_ARGS"

# Determine the Java command to use to start the JVM
findJava

# Check if the JVM needs a custom MaxPermSize option
HAS_PERM_SIZE=false
for arg in "$@" ; do
    case "$arg" in
        -XX:MaxPermSize=*)
            HAS_PERM_SIZE=true
            break
            ;;
    esac
done

if [ "$HAS_PERM_SIZE" = false ] ; then
    # The maximum permanent generation size is not set
    # Try to determine the default value
    if [ "$darwin" = "true" ] ; then
        # The default on Darwin is 64m
        DEFAULT_JVM_OPTS="$DEFAULT_JVM_OPTS \"-XX:MaxPermSize=64m\""
    fi
fi

# Split up the JVM options
# This is necessary to handle spaces in paths on Windows
for opt in $DEFAULT_JVM_OPTS ; do
    JVM_OPTS="$JVM_OPTS \"$opt\""
done
for opt in $JAVA_OPTS ; do
    JVM_OPTS="$JVM_OPTS \"$opt\""
done
for opt in $GRADLE_OPTS ; do
    JVM_OPTS="$JVM_OPTS \"$opt\""
done

# Wrap the CLASSPATH in quotes
CLASSPATH=\"$CLASSPATH\"

# Use exec to avoid leaving an extra shell process
exec "$JAVACMD" $JVM_OPTS $GRADLE_OPTS \
    -classpath "$CLASSPATH" \
    org.gradle.wrapper.GradleWrapperMain "$@"
