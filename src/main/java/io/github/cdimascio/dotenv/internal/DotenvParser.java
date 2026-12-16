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

        for (int i = 0; i < lines.size(); i++) {
            final var line = lines.get(i);
            if (line.trim().isEmpty() || line.startsWith("#") || line.startsWith("////")) {
                continue;
            }
            final var assignment = ASSIGNMENT.matcher(line);
            if (!assignment.find()) {
                malformed(i + 1, "");
                continue;
            }
            final var key = assignment.group(1);
            final var value = line.substring(assignment.end());
            if (value.startsWith("\"")) {
                i = readDoubleQuoted(lines, i, value.substring(1), key, entries);
            } else {
                final var single = singleLineValue(value);
                if (single == null) {
                    malformed(i + 1, " (unmatched quotes)");
                } else {
                    entries.add(new DotenvEntry(key, single));
                }
            }
        }
        return entries;
    }

    // Return the last physical line consumed by this entry.
    private int readDoubleQuoted(List<String> lines, int start, String first,
                                 String key, List<DotenvEntry> entries) {
        final var content = new StringBuilder();
        boolean inEscapedPair = false;
        for (int line = start; line < lines.size(); line++) {
            final var part = line == start ? first : lines.get(line);
            if (line > start) {
                content.append('\n');
            }
            int quote = part.indexOf('"');
            while (quote > 0 && part.charAt(quote - 1) == '\\') {
                inEscapedPair = !inEscapedPair;
                if (endsValue(part, quote, inEscapedPair, lines, line)) {
                    break;
                }
                quote = part.indexOf('"', quote + 1);
            }
            if (quote >= 0) {
                if (!validSuffix(part, quote)) {
                    return malformedBlock(lines, start, first, line);
                }
                content.append(part, 0, quote);
                entries.add(new DotenvEntry(key, content.toString()));
                return line;
            }
            content.append(part);
        }
        return malformedBlock(lines, start, first, lines.size() - 1);
    }

    private int malformedBlock(List<String> lines, int start, String first, int end) {
        malformed(start + 1, " (unmatched quotes)");
        // A lone quote used to be a single malformed line. Keep the next
        // assignment in lenient mode, but never replay a nonempty block.
        if (first.isEmpty() && end > start && ASSIGNMENT.matcher(lines.get(start + 1)).find()) {
            return start;
        }
        return end;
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

    // A backslash before the delimiter can be the last character of a path.
    // Prefer that interpretation before a comment, an assignment or EOF.
    private static boolean endsValue(String part, int quote, boolean inEscapedPair,
                                     List<String> lines, int line) {
        if (!validSuffix(part, quote)) {
            return false;
        }
        if (quote + 1 < part.length()) {
            return closesBeforeComment(part, quote, inEscapedPair);
        }
        return inEscapedPair || nextLineEndsValue(lines, line);
    }

    private static boolean closesBeforeComment(String part, int quote, boolean inEscapedPair) {
        // A spaced comment after a literal trailing backslash is final.
        // Otherwise a later delimiter can close \"#1\" or \"hello\" #1.
        if (inEscapedPair && part.charAt(quote + 1) != '#') {
            return true;
        }
        for (int i = part.indexOf('"', quote + 1); i >= 0; i = part.indexOf('"', i + 1)) {
            if (part.charAt(i - 1) != '\\' && validSuffix(part, i)) {
                return false;
            }
        }
        return true;
    }

    // Continue a pair spanning lines only when more value text follows.
    private static boolean nextLineEndsValue(List<String> lines, int line) {
        for (int i = line + 1; i < lines.size(); i++) {
            final var next = lines.get(i);
            if (!next.trim().isEmpty()) {
                return ASSIGNMENT.matcher(next).find() || next.startsWith("#") || next.startsWith("////");
            }
        }
        return true;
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
