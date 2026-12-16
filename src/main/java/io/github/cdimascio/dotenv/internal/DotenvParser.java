package io.github.cdimascio.dotenv.internal;

import io.github.cdimascio.dotenv.DotenvEntry;
import io.github.cdimascio.dotenv.DotenvException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static java.util.Collections.emptyList;

/**
 * (Internal) Parses .env file
 */
public class DotenvParser {

    private static final Pattern ASSIGNMENT = Pattern.compile("^\\s*([\\w.\\-]+)\\s*=\\s*");
    private static final Pattern SINGLE_QUOTED = Pattern.compile("'([^']*)'\\s*(?:#.*)?");

    private final DotenvReader reader;
    private final boolean throwIfMissing;
    private final boolean throwIfMalformed;

    /**
     * Creates a dotenv parser
     *
     * @param reader           the dotenv reader
     * @param throwIfMissing   if true, throws when the .env file is missing
     * @param throwIfMalformed if true, throws when the .env file is malformed
     */
    public DotenvParser(final DotenvReader reader, final boolean throwIfMissing, final boolean throwIfMalformed) {
        this.reader = reader;
        this.throwIfMissing = throwIfMissing;
        this.throwIfMalformed = throwIfMalformed;
    }

    /**
     * (Internal) parse the .env file
     *
     * @return a list of DotenvEntries
     * @throws DotenvException if an error is encountered during the parse
     */
    public List<DotenvEntry> parse() throws DotenvException {
        final var lines = lines();
        final var entries = new ArrayList<DotenvEntry>();

        for (int i = 0; i < lines.size(); i++) {
            final var line = lines.get(i);
            if (line.trim().isEmpty() || line.startsWith("#") || line.startsWith("////")) {
                continue;
            }

            final var assignment = ASSIGNMENT.matcher(line);
            if (!assignment.find()) {
                malformed(i);
                continue;
            }

            final var key = assignment.group(1);
            final var value = line.substring(assignment.end());
            if (value.startsWith("\"")) {
                final int end = readDoubleQuoted(lines, i, value, key, entries);
                if (end < 0) {
                    malformed(i);
                } else {
                    i = end;
                }
                continue;
            }

            final var singleQuoted = SINGLE_QUOTED.matcher(value);
            if (singleQuoted.matches()) {
                entries.add(new DotenvEntry(key, singleQuoted.group(1)));
                continue;
            }

            final int comment = value.indexOf('#');
            final var plain = (comment < 0 ? value : value.substring(0, comment)).trim();
            if (plain.endsWith("\"")) {
                malformed(i);
                continue;
            }
            entries.add(new DotenvEntry(key, plain));
        }
        return entries;
    }

    private void malformed(int index) {
        if (throwIfMalformed) {
            throw new DotenvException("Malformed entry at line " + (index + 1));
        }
    }

    // Only consume continuation lines once a valid closing quote is found.
    // On failure the caller can resume at the line after the opening quote.
    private static int readDoubleQuoted(List<String> lines, int start, String value,
                                        String key, List<DotenvEntry> entries) {
        final var content = new StringBuilder();
        for (int i = start; i < lines.size(); i++) {
            final String part = i == start ? value.substring(1) : lines.get(i);
            if (i > start) {
                content.append('\n');
            }
            for (int j = 0; j < part.length(); j++) {
                if (part.charAt(j) == '\\') {
                    j++; // Preserve escaped characters in the original text.
                } else if (part.charAt(j) == '"') {
                    final var tail = part.substring(j + 1).trim();
                    if (!tail.isEmpty() && !tail.startsWith("#")) {
                        return -1;
                    }
                    content.append(part, 0, j);
                    entries.add(new DotenvEntry(key, content.toString()));
                    return i;
                }
            }
            content.append(part);
        }
        return -1;
    }

    private List<String> lines() throws DotenvException {
        try {
            return reader.read();
        } catch (DotenvException e) {
            if (throwIfMissing)
                throw e;
            return emptyList();
        } catch (IOException e) {
            throw new DotenvException(e);
        }
    }
}
