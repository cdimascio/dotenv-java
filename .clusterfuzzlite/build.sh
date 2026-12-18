#!/bin/bash
set -eu

classes=$(mktemp -d)
javac --release 11 -encoding UTF-8 -d "$classes" \
    $(find src/main/java/io -name '*.java') .clusterfuzzlite/DotenvParserFuzzer.java
jar cf "$OUT/parser.jar" -C "$classes" .
jar cMf "$OUT/DotenvParserFuzzer_seed_corpus.zip" -C .clusterfuzzlite/seeds .

cat > "$OUT/DotenvParserFuzzer" <<SCRIPT
#!/bin/bash
# LLVMFuzzerTestOneInput for fuzzer detection.
dir=\$(dirname "\$0")
export LD_LIBRARY_PATH="$JVM_LD_LIBRARY_PATH:\$dir"
exec "\$dir/jazzer_driver" --agent_path="\$dir/jazzer_agent_deploy.jar" \
    --cp="\$dir/parser.jar" --target_class=io.github.cdimascio.dotenv.fuzz.DotenvParserFuzzer \
    --jvm_args=-Xmx2048m:-Djava.awt.headless=true "\$@"
SCRIPT
chmod +x "$OUT/DotenvParserFuzzer"
