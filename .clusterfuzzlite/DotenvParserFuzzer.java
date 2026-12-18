package io.github.cdimascio.dotenv.fuzz;

import io.github.cdimascio.dotenv.DotenvException;
import io.github.cdimascio.dotenv.internal.DotenvParser;
import io.github.cdimascio.dotenv.internal.DotenvReader;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public final class DotenvParserFuzzer {
    public static void fuzzerTestOneInput(byte[] input) {
        var lines = new String(input, StandardCharsets.UTF_8).lines().collect(Collectors.toList());
        var reader = new DotenvReader(".", ".env") {
            @Override
            public List<String> read() {
                return lines;
            }
        };

        // Lenient parsing must handle malformed input without throwing.
        var lenient = new DotenvParser(reader, true, false).parse();
        try {
            var strict = new DotenvParser(reader, true, true).parse();
            if (strict.size() != lenient.size()) {
                throw new AssertionError("Entry counts differ");
            }
            for (int i = 0; i < strict.size(); i++) {
                if (!strict.get(i).getKey().equals(lenient.get(i).getKey())
                        || !strict.get(i).getValue().equals(lenient.get(i).getValue())) {
                    throw new AssertionError("Entries differ at index " + i);
                }
            }
        } catch (DotenvException expected) {
            // Strict parsing can reject malformed entries.
        }
    }
}
