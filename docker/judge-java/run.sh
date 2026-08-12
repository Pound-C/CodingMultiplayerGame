#!/bin/sh
# Compiles /box/Main.java (read-only mount) into the writable /tmp tmpfs, then runs it.
# Exit code 42 is a sentinel this judge's Java caller checks for "compile failed".

javac -d /tmp /box/Main.java 2>/tmp/compile_err.txt
if [ $? -ne 0 ]; then
  cat /tmp/compile_err.txt >&2
  exit 42
fi

exec java -cp /tmp -Xmx200m -Xss8m Main
