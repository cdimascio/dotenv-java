# dotenv-java with Maven

This example uses dotenv-java 3.3.0 from Maven Central.
With Maven 3.9.x and JDK 11 or later, run the following from a fresh checkout.

```sh
cd examples/maven-simple
mvn -q compile exec:java
```

With no local `.env` or host overrides, the example prints

```text
MY_ENV: MY_VALUE
MY_ENV2: Default Value
```

[`src/main/resources/.env`](src/main/resources/.env) supplies `MY_ENV`.
The example uses a fallback for `MY_ENV2` because the file omits it.
Maven packages this file in the JAR, so keep real secrets out of it.

To see how host variables take precedence, try this in a POSIX shell.

```sh
MY_ENV=override MY_ENV2=set mvn -q compile exec:java
```

The output changes to `MY_ENV: override` and `MY_ENV2: set`.

## Running on the Java module path

The Maven command above runs on the classpath. When launching the packaged
example as a named module, put a copy of the sample `.env` in the process's
working directory. The dotenv-java module cannot load the resource from
inside the example module.

## License

The example is licensed under MIT. The dotenv-java library is licensed under Apache 2.0.
