package io.github.cdimascio.examples.dotenv;

import io.github.cdimascio.dotenv.Dotenv;

public class Main {
    public static void main(String[] args) {
        var env = Dotenv.load();
        System.out.println("MY_ENV: " + env.get("MY_ENV"));
        System.out.println("MY_ENV2: " + env.get("MY_ENV2", "Default Value"));
    }
}
