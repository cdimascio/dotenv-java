package tests;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvBuilder;
import io.github.cdimascio.dotenv.DotenvException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuotedValuesTests {
    @TempDir
    Path directory;

    private DotenvBuilder configure(String contents) throws IOException {
        Files.writeString(directory.resolve("test.env"), contents);
        return Dotenv.configure().directory(directory.toString()).filename("test.env");
    }

    private Dotenv load(String contents) throws IOException {
        return configure(contents).load();
    }

    @Test
    void removesMatchingQuotes() throws IOException {
        final var dotenv = load("PLAIN=value\nSINGLE='value'\nDOUBLE=\"value\"\nEMPTY=''\n");

        assertEquals("value", dotenv.get("PLAIN"));
        assertEquals("value", dotenv.get("SINGLE"));
        assertEquals("value", dotenv.get("DOUBLE"));
        assertEquals("", dotenv.get("EMPTY"));
    }

    @Test
    void preservesSingleQuotedContents() throws IOException {
        final var dotenv = load("SPACES=  '  café  '  \n"
            + "HASH='value#part' # trailing comment\n"
            + "DOUBLE_INSIDE='say \"hello\"'\n"
            + "BACKSLASH='literal\\nvalue'\n");

        assertEquals("  café  ", dotenv.get("SPACES"));
        assertEquals("value#part", dotenv.get("HASH"));
        assertEquals("say \"hello\"", dotenv.get("DOUBLE_INSIDE"));
        assertEquals("literal\\nvalue", dotenv.get("BACKSLASH"));
    }

    @Test
    void preservesUnquotedApostrophes() throws IOException {
        final var dotenv = load("APOSTROPHE=it's unchanged\nTRAILING=parents'\n");

        assertEquals("it's unchanged", dotenv.get("APOSTROPHE"));
        assertEquals("parents'", dotenv.get("TRAILING"));
    }

    @Test
    void reportsLineNumbersWithoutEntryContents() {
        var invalid = assertThrows(DotenvException.class, () -> load("# comment\n\nbad key=secret"));
        assertEquals("Malformed entry at line 3", invalid.getMessage());

        var unmatched = assertThrows(DotenvException.class, () -> load("A=ok\nTOKEN=secret\""));
        assertEquals("Malformed entry at line 2 (unmatched quotes)", unmatched.getMessage());

        var multiline = assertThrows(DotenvException.class, () -> load("A=ok\nTOKEN=\"secret\nB=\"private\""));
        assertEquals("Malformed entry at line 2 (unmatched quotes)", multiline.getMessage());
    }

    private String quotedValue(String literal) throws IOException {
        final String contents = "DOTENV_QUOTED=" + literal + "\nDOTENV_AFTER=ok\n";
        final var strict = load(contents);
        final var lenient = configure(contents).ignoreIfMalformed().load();
        assertEquals("ok", strict.get("DOTENV_AFTER"), literal);
        assertEquals("ok", lenient.get("DOTENV_AFTER"), literal);
        assertEquals(strict.get("DOTENV_QUOTED"), lenient.get("DOTENV_QUOTED"), literal);
        return strict.get("DOTENV_QUOTED");
    }

    @Test
    void preservesApostrophesInsideSingleQuotes() throws IOException {
        assertEquals("O'Reilly", quotedValue("'O'Reilly'"));
        assertEquals("don't", quotedValue("'don't'"));
        assertEquals("user\\'s value", quotedValue("'user\\'s value'"));
        assertEquals("{\"author\":\"O'Reilly\"}", quotedValue("'{\"author\":\"O'Reilly\"}'"));
    }

    @Test
    void preservesDoubleQuotesInsideSingleQuotes() throws IOException {
        assertEquals("He said \"hello\" #1", quotedValue("'He said \"hello\" #1' # \"comment\""));
        assertEquals("\"quoted\"", quotedValue("'\"quoted\"'"));
    }

    @Test
    void preservesApostrophesAndEscapedQuotesInsideDoubleQuotes() throws IOException {
        assertEquals("O'Reilly #1", quotedValue("\"O'Reilly #1\" # it's a comment"));
        assertEquals("'quoted'", quotedValue("\"'quoted'\""));
        assertEquals("say \\\"hello\\\"", quotedValue("\"say \\\"hello\\\"\""));
        assertEquals("x\\\\\"y", quotedValue("\"x\\\\\"y\""));
    }

    @Test
    void trailingBackslashDoesNotConsumeTheFollowingAssignment() throws IOException {
        assertEquals("C:\\work\\", quotedValue("\"C:\\work\\\""));
        assertEquals("C:\\work\\", quotedValue("'C:\\work\\'"));
        var dotenv = load("DOTENV_DIR=\"C:\\work\\\"\nDOTENV_AFTER=ok\n# \"\n");
        assertEquals("C:\\work\\", dotenv.get("DOTENV_DIR"));
        assertEquals("ok", dotenv.get("DOTENV_AFTER"));
    }

    @Test
    void commentQuotesCannotChangeATrailingBackslash() throws IOException {
        assertEquals("C:\\work\\", quotedValue("\"C:\\work\\\" # directory"));
        assertEquals("C:\\work\\", quotedValue("\"C:\\work\\\" # \\\"comment\\\""));
        assertEquals("C:\\work\\", quotedValue("\"C:\\work\\\" # \"comment\""));
    }

    @Test
    void escapedQuoteAndTrailingBackslashLeaveTheNextKeyIntact() throws IOException {
        assertEquals("a\\\"b\\", quotedValue("\"a\\\"b\\\""));
        assertEquals("a\\\"b\\", quotedValue("\"a\\\"b\\\" # comment"));
        assertEquals("a\\\"b\\", quotedValue("\"a\\\"b\\\"\n"));
        assertEquals("a\\\"b\\", load("DOTENV_LAST=\"a\\\"b\\\"").get("DOTENV_LAST"));
    }

    @Test
    void escapedPairCanSpanContinuationLines() throws IOException {
        String text = "say \\\"hello\nworld\\\"\ntoday";
        assertEquals(text, quotedValue("\"" + text + "\""));
    }

    @Test
    void loneQuoteBeforeAnAssignmentDoesNotConsumeSubsequentKeys() throws IOException {
        String contents = "DOTENV_BAD=\"\nDOTENV_SECOND=valid\nDOTENV_THIRD=valid";
        var dotenv = configure(contents).ignoreIfMalformed().load();
        assertNull(dotenv.get("DOTENV_BAD"));
        assertEquals("valid", dotenv.get("DOTENV_SECOND"));
        assertEquals("valid", dotenv.get("DOTENV_THIRD"));
        assertThrows(DotenvException.class, () -> load(contents));
    }

    @Test
    void assignmentAfterLeadingNewlineStaysInsideACompleteValue() throws IOException {
        String contents = "DOTENV_TEXT=\"\nDOTENV_INNER=literal\nlast\"";
        var dotenv = load(contents);
        assertEquals("\nDOTENV_INNER=literal\nlast", dotenv.get("DOTENV_TEXT"));
        assertNull(dotenv.get("DOTENV_INNER"));
    }

    @Test
    void preservesMultilineTextAndIgnoresOnlyTheTrailingComment() throws IOException {
        String text = "O'Reilly\n\n  'quoted text'  \nDOTENV_INNER=literal\n# literal comment\nlast";
        assertEquals(text, quotedValue("\"" + text + "\" # trailing comment"));
        var dotenv = load("DOTENV_TEXT=\"" + text + "\"\nDOTENV_AFTER=ok");
        assertNull(dotenv.get("DOTENV_INNER"));
        assertEquals("ok", dotenv.get("DOTENV_AFTER"));
    }

    @Test
    void preservesEscapedDoubleQuotesAcrossLines() throws IOException {
        String text = "first\nO'Reilly said \\\"hello\\\" today\nlast";
        assertEquals(text, quotedValue("\"" + text + "\""));
        assertEquals("first\nsecond", quotedValue("\"first\r\nsecond\""));
    }

    @Test
    void embeddedHashDoesNotEndAMultilineValue() throws IOException {
        String text = "first\n# hash\nmore text\nlast";
        assertEquals(text, quotedValue("\"" + text + "\" # ignored"));
    }

    @Test
    void escapedQuoteAtLineEndCanContinueAMultilineValue() throws IOException {
        String text = "first\nO'Reilly said \\\"hello\\\"\nlast";
        assertEquals(text, quotedValue("\"" + text + "\""));
    }

    @Test
    void quotedApostrophesAndHashesArePreservedBeforeComments() throws IOException {
        assertEquals("O'Reilly", quotedValue("'O'Reilly' # author name"));
        assertEquals("O'Reilly #1", quotedValue("'O'Reilly #1' # it's a comment"));
        assertEquals("{\"author\":\"O'Reilly #1\"}", quotedValue("'{\"author\":\"O'Reilly #1\"}' # comment"));
    }

    @Test
    void escapedDoubleQuotesDoNotTurnHashesIntoComments() throws IOException {
        assertEquals("say \\\"hello\\\" #1", quotedValue("\"say \\\"hello\\\" #1\" # comment"));
        assertEquals("say \\\"#1\\\" today", quotedValue("\"say \\\"#1\\\" today\" # comment"));
        assertEquals("say \\\"hello\\\" today\nlast", quotedValue("\"say \\\"hello\\\" today\nlast\" # comment"));
    }

    @Test
    void openingQuoteOnItsOwnLinePreservesTheLeadingNewline() throws IOException {
        assertEquals("\nfirst\nsecond", quotedValue("\"\nfirst\nsecond\""));
        assertEquals("\n", quotedValue("\"\n\""));
    }

    @Test
    void unterminatedValueReportsOpeningLineAndDoesNotReplayAssignments() throws IOException {
        String contents = "DOTENV_GOOD=ok\nTOKEN=\"secret\nDOTENV_INNER=private";
        var error = assertThrows(DotenvException.class, () -> load(contents));
        assertEquals("Malformed entry at line 2 (unmatched quotes)", error.getMessage());
        var dotenv = configure(contents).ignoreIfMalformed().load();
        assertEquals("ok", dotenv.get("DOTENV_GOOD"));
        assertNull(dotenv.get("DOTENV_INNER"));
        assertNull(dotenv.get("TOKEN"));
    }

    @Test
    void invalidSuffixOnlyDiscardsTheMalformedEntry() throws IOException {
        String contents = "DOTENV_BAD=\"John\"extra\nDOTENV_AFTER=ok";
        var error = assertThrows(DotenvException.class, () -> load(contents));
        assertEquals("Malformed entry at line 1 (unmatched quotes)", error.getMessage());
        var dotenv = configure(contents).ignoreIfMalformed().load();
        assertNull(dotenv.get("DOTENV_BAD"));
        assertEquals("ok", dotenv.get("DOTENV_AFTER"));
    }

    @Test
    void singleQuotesCurrentlyDoNotStartAMultilineValue() {
        var error = assertThrows(DotenvException.class, () -> load("NOTE='first\nlast'"));
        assertEquals("Malformed entry at line 2", error.getMessage());
    }

    @Test
    void preservesEmptyAndWhitespaceOnlyQuotedValues() throws IOException {
        for (String quote : new String[]{"'", "\""}) {
            assertEquals("", quotedValue(quote + quote + " # empty"));
            assertEquals("  ", quotedValue(quote + "  " + quote + " # spaces"));
            assertEquals("  café  ", quotedValue(quote + "  café  " + quote));
        }
    }

    @Test
    void malformedMultilineContentCannotOverrideAnEarlierProperty() throws IOException {
        String key = "DOTENV_TEST_MULTILINE_MODE";
        String note = "DOTENV_TEST_MULTILINE_NOTE";
        String oldNote = System.getProperty(note);
        String previous = System.getProperty(key);
        try {
            for (String ending : new String[]{"", "\nlast\" trailing text"}) {
                var dotenv = configure(key + "=production\n" + note + "=\"example\n" + key + "=demo" + ending)
                    .ignoreIfMalformed().systemProperties().load();
                assertEquals("production", dotenv.get(key));
                assertEquals("production", System.getProperty(key));
            }
        } finally {
            if (oldNote == null) {
                System.clearProperty(note);
            } else {
                System.setProperty(note, oldNote);
            }
            if (previous == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, previous);
            }
        }
    }
}
