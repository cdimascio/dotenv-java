# Contributing

## Develop

Use JDK 11 and Maven. Run `mvn -version` to confirm Maven uses Java 11, matching CI.

1. Fork the repository, clone your fork and create a branch.
2. Run `mvn test` from the repository root.
3. Make your change and add tests for any new behavior.
4. Run the full build below and open a pull request against `master`.

## Add yourself as a contributor

Once your PR has been merged, add the following comment to your PR:

>@all-contributors please add @username for code and test!

_Replace code and test with doc or test or infra or some combination depending on your contribution._

## Package

Run the tests, build the JARs and generate the coverage report. Keeping Javadoc under `target` leaves the tracked documentation unchanged.

```shell
mvn -Djavadoc.dir=target/generated-javadoc clean verify jacoco:report
```

## Parser fuzzing

Pull requests that change Java sources or the fuzzing setup run ClusterFuzzLite
for two minutes. The Jazzer target in `.clusterfuzzlite/DotenvParserFuzzer.java`
parses the same in-memory lines twice. Lenient mode must accept any input.
When strict mode succeeds, both modes must return the same ordered entries.

Add small synthetic inputs to `.clusterfuzzlite/seeds/`. Never include real
credentials. For each parser bug found, add a regression test to the Maven suite.

## Release Process

Maintainers should update the version in `pom.xml` and the README examples, add a
changelog entry, and build the release with JDK 25. Confirm the JDK with `mvn -version`.
The release profile requires JDK 25. Keep `maven.compiler.release` at 11 so the
library remains usable on Java 11. CI tests JDKs 11, 17, 21, 25 and 27 and
runs the JDK 25 JAR on Java 11.

```shell
mvn -Djavadoc.dir=target/generated-javadoc clean verify jacoco:report
```

### Maven Central

Setting `performRelease=true` activates the `release-sign-artifacts` profile.
It signs artifacts locally and skips uploads by default. Publishing uses the
[Central Portal](https://central.sonatype.org/publish/publish-portal-maven/).
Configure a Central Portal user token in Maven's `settings.xml` under the
server ID `ossrh` and configure a GPG signing key. Legacy OSSRH credentials may
need to be replaced with a Portal token. Never commit credentials.

```shell
# Build and sign locally
mvn -Djavadoc.dir=target/generated-javadoc -DperformRelease=true clean verify

# Build a signed Central bundle locally without uploading
mvn -Djavadoc.dir=target/generated-javadoc -DperformRelease=true -Dcentral.skipUpload=true clean deploy
```

After review, explicitly enable upload with `-Dcentral.skipUpload=false`. The
Portal validates the deployment and requires manual publication.

After publishing, tag the release commit and create a GitHub release with the
changelog and signed artifacts.

### GitHub Packages

For a separate GitHub Packages publication, configure the `github` Maven server
and use the repository URL
`https://maven.pkg.github.com/cdimascio/dotenv-java` with Maven's
`altDeploymentRepository` option. See the
[GitHub Maven registry guide](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-apache-maven-registry).

### OpenSSF Security Scorecard
- Get Analysis Result: https://api.securityscorecards.dev/#/results/getResult
  - enter platform=github.com, org=cdimascio, repo=dotenv-java
- Step Security - Secure Your Repo Analysis + auto PR - https://app.stepsecurity.io/securerepo
- Step Security - For Repo - https://app.stepsecurity.io/github/cdimascio/actions/dashboard
- OpenSSF Badget Analysis https://www.bestpractices.dev/en/projects/9407


### GPG Key notes

-  `cat ~/.gnupg/gpg.conf`
Note that the keyserver is specified
```
auto-key-retrieve
no-emit-version
keyserver hkp://keyserver.ubuntu.com
```

```

Send and validate keys are present on the keyserver
``shell
# send public key
gpg --keyserver keyserver.ubuntu.com --send-keys D4E6A3593F7EC1BBC039AC99896F36215850D4C7

# search public key
gpg --keyserver keyserver.ubuntu.com --search-keys D4E6A3593F7EC1BBC039AC99896F36215850D4C7

```
