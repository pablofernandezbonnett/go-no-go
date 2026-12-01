# Fall back to JDK 27 on macOS when JDK 26 is unavailable.
if [ -z "${ORG_GRADLE_PROJECT_gonogoJavaVersion+x}" ] &&
  [ "$(uname -s)" = Darwin ] &&
  ! /usr/libexec/java_home -F -v 26 >/dev/null 2>&1 &&
  /usr/libexec/java_home -F -v 27 >/dev/null 2>&1; then
  export ORG_GRADLE_PROJECT_gonogoJavaVersion=27
fi
