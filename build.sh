#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")"
mkdir -p build/main build/test docs
find build/main build/test -name '*.class' -delete
javac -encoding UTF-8 -source 17 -target 17 -d build/main $(find src -name '*.java')
jar --create --file EgyptianRatscrew.jar --main-class Main -C build/main . -C assets .
javac -encoding UTF-8 -source 17 -target 17 -cp EgyptianRatscrew.jar -d build/test tests/view/*.java
java -Djava.awt.headless=true -cp EgyptianRatscrew.jar:build/test view.Run | tee docs/results.txt
java -cp EgyptianRatscrew.jar:build/test view.DesignCheck | tee docs/design-results.txt
java -cp EgyptianRatscrew.jar:build/test view.RecoveryCheck | tee docs/recovery-results.txt
