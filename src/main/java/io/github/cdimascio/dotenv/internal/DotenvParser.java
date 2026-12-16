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
    // An apostrophe inside a word is content. Only a delimiter followed by
    // whitespace and a comment or end of line can close the outer quotes.
    private static final Pattern SINGLE_QUOTED = Pattern.compile("'(.*?)'\\s*(?:#.*)?");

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

        String pendingKey = null;
        int entryLine = 0;
        final var content = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            final var line = lines.get(i);
            final String part;
            if (pendingKey == null) {
                if (line.trim().isEmpty() || line.startsWith("#") || line.startsWith("////")) {
                    continue;
                }
                entryLine = i + 1;
                final var assignment = ASSIGNMENT.matcher(line);
                if (!assignment.find()) {
                    malformed(entryLine, "");
                    continue;
                }
                final var key = assignment.group(1);
                final var value = line.substring(assignment.end());
                if (!value.startsWith("\"")) {
                    final var single = singleLineValue(value);
                    if (single == null) {
                        malformed(entryLine, " (unmatched quotes)");
                    } else {
                        entries.add(new DotenvEntry(key, single));
                    }
                    continue;
                }
                // Preserve the legacy lone-quote error before a separate quoted
                // assignment. Its opening quote cannot be multiline content.
                if (value.equals("\"") && i + 1 < lines.size() && startsQuotedAssignment(lines.get(i + 1))) {
                    malformed(entryLine, " (unmatched quotes)");
                    continue;
                }
                pendingKey = key;
                content.setLength(0);
                part = value.substring(1);
            } else {
                content.append('\n');
                part = line;
            }

            final int end = closingQuote(part);
            if (end < 0) {
                content.append(part);
                continue;
            }
            if (validSuffix(part, end)) {
                content.append(part, 0, end);
                entries.add(new DotenvEntry(pendingKey, content.toString()));
            } else {
                malformed(entryLine, " (unmatched quotes)");
            }
            // Never reparse the contents of a malformed block as assignments.
            pendingKey = null;
        }
        if (pendingKey != null) {
            malformed(entryLine, " (unmatched quotes)");
        }
        return entries;
    }

    private static boolean startsQuotedAssignment(String line) {
        final var assignment = ASSIGNMENT.matcher(line);
        return assignment.find() && line.startsWith("\"", assignment.end());
    }

    private static String singleLineValue(String value) {
        final var single = SINGLE_QUOTED.matcher(value);
        if (single.matches()) {
            return single.group(1);
        }
        final int hash = value.indexOf('#');
        final var plain = (hash < 0 ? value : value.substring(0, hash)).trim();
        return plain.endsWith("\"") ? null : plain;
    }

    private void malformed(int line, String detail) {
        if (throwIfMalformed) {
            throw new DotenvException("Malformed entry at line " + line + detail);
        }
    }

    private static boolean validSuffix(String part, int quote) {
        int i = quote + 1;
        while (i < part.length() && Character.isWhitespace(part.charAt(i))) {
            i++;
        }
        return i == part.length() || part.charAt(i) == '#';
    }

    private static int closingQuote(String part) {
        boolean insideEscapedPair = false;
        final int lastEscapedQuote = part.lastIndexOf("\\\"");
        for (int i = part.indexOf('"'); i >= 0; i = part.indexOf('"', i + 1)) {
            if (i == 0 || part.charAt(i - 1) != '\\') {
                return i;
            }
            // A final backslash in a path is literal. A paired \"...\" at
            // the end of a line, however, belongs to the multiline text.
            if (!insideEscapedPair && i - 1 == lastEscapedQuote && validSuffix(part, i)) {
                return i;
            }
            insideEscapedPair = !insideEscapedPair;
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
