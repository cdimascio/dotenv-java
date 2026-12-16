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

    private void checkValue(String literal, String expected) throws IOException {
        final String contents = "DOTENV_QUOTED=" + literal + "\nDOTENV_AFTER=ok\n";
        for (var dotenv : new Dotenv[]{load(contents), configure(contents).ignoreIfMalformed().load()}) {
            assertEquals(expected, dotenv.get("DOTENV_QUOTED"), literal);
            assertEquals("ok", dotenv.get("DOTENV_AFTER"), literal);
        }
    }

    @Test
    void preservesApostrophesInsideSingleQuotes() throws IOException {
        checkValue("'O'Reilly'", "O'Reilly");
        checkValue("'don't'", "don't");
        checkValue("'user\\'s value'", "user\\'s value");
        checkValue("'{\"author\":\"O'Reilly\"}'", "{\"author\":\"O'Reilly\"}");
    }

    @Test
    void preservesDoubleQuotesInsideSingleQuotes() throws IOException {
        checkValue("'He said \"hello\" #1' # \"comment\"", "He said \"hello\" #1");
        checkValue("'\"quoted\"'", "\"quoted\"");
    }

    @Test
    void preservesApostrophesAndEscapedQuotesInsideDoubleQuotes() throws IOException {
        checkValue("\"O'Reilly #1\" # it's a comment", "O'Reilly #1");
        checkValue("\"'quoted'\"", "'quoted'");
        checkValue("\"say \\\"hello\\\"\"", "say \\\"hello\\\"");
        checkValue("\"x\\\\\"y\"", "x\\\\\"y");
    }

    @Test
    void trailingBackslashDoesNotConsumeTheFollowingAssignment() throws IOException {
        checkValue("\"C:\\work\\\"", "C:\\work\\");
        checkValue("'C:\\work\\'", "C:\\work\\");
        checkValue("\"C:\\work\\\" # directory", "C:\\work\\");
        var dotenv = load("DOTENV_DIR=\"C:\\work\\\"\nDOTENV_AFTER=ok\n# \"\n");
        assertEquals("C:\\work\\", dotenv.get("DOTENV_DIR"));
        assertEquals("ok", dotenv.get("DOTENV_AFTER"));
    }

    @Test
    void preservesMultilineTextAndIgnoresOnlyTheTrailingComment() throws IOException {
        String text = "O'Reilly\n\n  'quoted text'  \nDOTENV_INNER=literal\n# literal comment\nlast";
        checkValue("\"" + text + "\" # trailing comment", text);
        var dotenv = load("DOTENV_TEXT=\"" + text + "\"\nDOTENV_AFTER=ok");
        assertNull(dotenv.get("DOTENV_INNER"));
        assertEquals("ok", dotenv.get("DOTENV_AFTER"));
    }

    @Test
    void preservesEscapedDoubleQuotesAcrossLines() throws IOException {
        String text = "first\nO'Reilly said \\\"hello\\\" today\nlast";
        checkValue("\"" + text + "\"", text);
        checkValue("\"first\r\nsecond\"", "first\nsecond");
    }

    @Test
    void embeddedHashDoesNotEndAMultilineValue() throws IOException {
        String text = "first\n# hash\nmore text\nlast";
        checkValue("\"" + text + "\" # ignored", text);
    }

    @Test
    void escapedQuoteAtLineEndCanContinueAMultilineValue() throws IOException {
        String text = "first\nO'Reilly said \\\"hello\\\"\nlast";
        checkValue("\"" + text + "\"", text);
    }

    @Test
    void quotedApostrophesAndHashesArePreservedBeforeComments() throws IOException {
        checkValue("'O'Reilly' # author name", "O'Reilly");
        checkValue("'O'Reilly #1' # it's a comment", "O'Reilly #1");
        checkValue("'{\"author\":\"O'Reilly #1\"}' # comment", "{\"author\":\"O'Reilly #1\"}");
    }

    @Test
    void escapedDoubleQuotesDoNotTurnHashesIntoComments() throws IOException {
        checkValue("\"say \\\"hello\\\" #1\" # comment", "say \\\"hello\\\" #1");
        checkValue("\"say \\\"#1\\\" today\" # comment", "say \\\"#1\\\" today");
        checkValue("\"say \\\"hello\\\" today\nlast\" # comment", "say \\\"hello\\\" today\nlast");
    }

    @Test
    void openingQuoteOnItsOwnLinePreservesTheLeadingNewline() throws IOException {
        checkValue("\"\nfirst\nsecond\"", "\nfirst\nsecond");
        checkValue("\"\n\"", "\n");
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
            checkValue(quote + quote + " # empty", "");
            checkValue(quote + "  " + quote + " # spaces", "  ");
            checkValue(quote + "  café  " + quote, "  café  ");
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
