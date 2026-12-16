package tests;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvBuilder;
import io.github.cdimascio.dotenv.DotenvException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MalformedEntryTests {
    @TempDir
    Path directory;

    private DotenvBuilder configure(String contents) throws IOException {
        Files.writeString(directory.resolve("test.env"), contents);
        return Dotenv.configure().directory(directory.toString()).filename("test.env");
    }

    @Test
    void reportsOnlyLineNumberForMalformedEntries() throws IOException {
        for (String line : new String[]{"bad key=private", "DOTENV_TEST_BAD=private\"", "DOTENV_TEST_BAD=\"private\"extra\""}) {
            var builder = configure("# comment\n\n" + line);
            var error = assertThrows(DotenvException.class, builder::load);
            assertEquals("Malformed entry at line 3", error.getMessage());
        }
    }

    @Test
    void reportsOpeningLineForUnterminatedValues() throws IOException {
        var builder = configure("GOOD=ok\nDOTENV_TEST_BAD=\"private\nmore private text\nDOTENV_TEST_NEXT=ok\n");
        var error = assertThrows(DotenvException.class, builder::load);
        assertEquals("Malformed entry at line 2", error.getMessage());
    }

    @Test
    void recoversAssignmentsAfterUnterminatedValues() throws IOException {
        var dotenv = configure("DOTENV_TEST_BAD=\"private\nDOTENV_TEST_NEXT=ok\nDOTENV_TEST_OTHER=\"value\"\nDOTENV_TEST_LAST=\"unfinished\nDOTENV_TEST_END=done")
            .ignoreIfMalformed().load();
        assertNull(dotenv.get("DOTENV_TEST_BAD"));
        assertNull(dotenv.get("DOTENV_TEST_LAST"));
        assertEquals("ok", dotenv.get("DOTENV_TEST_NEXT"));
        assertEquals("value", dotenv.get("DOTENV_TEST_OTHER"));
        assertEquals("done", dotenv.get("DOTENV_TEST_END"));
    }

    @Test
    void preservesAssignmentsInsideValidMultilineValues() throws IOException {
        var dotenv = configure("DOTENV_TEST_TEXT=\"first\nDOTENV_TEST_NESTED=value\n# part of value\nlast\" # comment\nDOTENV_TEST_NEXT=ok").load();
        assertEquals("first\nDOTENV_TEST_NESTED=value\n# part of value\nlast", dotenv.get("DOTENV_TEST_TEXT"));
        assertNull(dotenv.get("DOTENV_TEST_NESTED"));
        assertEquals("ok", dotenv.get("DOTENV_TEST_NEXT"));
    }

    @Test
    void recoversSingleQuotedValueAfterBrokenDoubleQuote() throws IOException {
        var dotenv = configure("DOTENV_TEST_BAD=\"\nTEST_KEY='value#3' # comment\n")
            .ignoreIfMalformed().load();
        assertNull(dotenv.get("DOTENV_TEST_BAD"));
        assertEquals("value#3", dotenv.get("TEST_KEY"));
    }

    @Test
    void escapedQuotesDoNotCloseMultilineValues() throws IOException {
        var dotenv = configure("DOTENV_TEST_TEXT=\"first \\\"word\\\" # text\nlast\" # comment").load();
        assertEquals("first \\\"word\\\" # text\nlast", dotenv.get("DOTENV_TEST_TEXT"));
    }
}
