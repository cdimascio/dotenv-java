package checks;

import io.github.cdimascio.dotenv.Dotenv;

class CheckJava11 {
    public static void main(String[] args) {
        if (Runtime.version().feature() != 11) {
            throw new AssertionError("Run this compatibility check on Java 11");
        }
        var dotenv = Dotenv.configure().directory("src/test/resources").ignoreIfMalformed().load();
        boolean found = dotenv.entries(Dotenv.Filter.DECLARED_IN_ENV_FILE).stream()
            .anyMatch(e -> e.getKey().equals("MY_TEST_EV1") && e.getValue().equals("my test ev 1"));
        if (!found) {
            throw new AssertionError("Could not read the test fixture using the packaged library");
        }
    }
}
