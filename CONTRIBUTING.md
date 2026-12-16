# Contributing

## Develop

1. Fork this repo

2. Build the project

  ```shell
  # java >=8 required
  export JAVA_HOME=/path/to/java8/home

  mvn build
  ```

3. Make a change

  Fix a bug, add a feature, update the doc, etc

4. Run the Tests

  ```shell
  mvn test
  ```

5. Create a Pull Request (PR)

## Add yourself as a contributor

Once your PR has been merged, add the following comment to your PR:

>@all-contributors please add @username for code and test!

_Replace code and test with doc or test or infra or some combination depending on your contribution._

## Package

Run the following to ensure the package step succeeds.

```shell
mvn clean test jacoco:report package 
```

## Release Process

Maintainers should update the version in `pom.xml` and the README examples, add a
changelog entry, and run the Java 11 build before tagging the release.

```shell
mvn -Djavadoc.dir=target/generated-javadoc clean test jacoco:report package
```

### Maven Central

The `performRelease` profile signs artifacts and publishes through the
[Central Portal](https://central.sonatype.org/publish/publish-portal-maven/).
Configure a Central Portal user token in Maven's `settings.xml` under the
server ID `ossrh` and configure a GPG signing key. Legacy OSSRH credentials may
need to be replaced with a Portal token. Never commit credentials.

```shell
# Build and sign locally
mvn -Djavadoc.dir=target/generated-javadoc -DperformRelease=true clean verify

# Build a signed Central bundle locally without uploading
mvn -Djavadoc.dir=target/generated-javadoc -DperformRelease=true -DskipUpload=true clean deploy
```

After review, explicitly enable upload with -Dcentral.skipUpload=false. The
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
