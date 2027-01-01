## 3.3.1

* Treat a null or empty filename as a missing file at `load()` time. This prevents `filename(null)` from reading a file named `null` and `filename("")` from reading the directory itself. By default, loading throws `DotenvException`. With `ignoreIfMissing()`, loading continues with host environment variables only. To load a file named `null`, use `filename("null")` ([#118](https://github.com/cdimascio/dotenv-java/pull/118)).
* Clarify how to load custom files. For example, use `directory("/etc/app").filename("myenv")` for `/etc/app/myenv` ([#117](https://github.com/cdimascio/dotenv-java/pull/117), [#118](https://github.com/cdimascio/dotenv-java/pull/118)).
* Update the Maven example and verify that release builds produced with JDK 25 run on Java 11 ([#102](https://github.com/cdimascio/dotenv-java/pull/102), [#101](https://github.com/cdimascio/dotenv-java/pull/101)).

## 3.3.0

### Upgrading

* Check double-quoted values for missing closing quotes and unexpected text after the closing quote. Strict parsing now throws `DotenvException` for these cases, which could previously cause entries to disappear silently ([#98](https://github.com/cdimascio/dotenv-java/pull/98)).
* With `ignoreIfMalformed()`, an unfinished value with text on its opening line is discarded along with its continuation lines. A lone opening quote that never forms a valid value is skipped on its own when the next line is an assignment ([#98](https://github.com/cdimascio/dotenv-java/pull/98)).

### Changes

* Correct build badges, Java 11 instructions and local release examples ([#93](https://github.com/cdimascio/dotenv-java/pull/93)) ([25c7bad](https://github.com/cdimascio/dotenv-java/commit/25c7bad))
* Fix quoted comments and multiline parsing while preserving trailing backslashes ([#98](https://github.com/cdimascio/dotenv-java/pull/98)) ([d70eefc](https://github.com/cdimascio/dotenv-java/commit/d70eefc))
* Make quoted-value assertions explicit in JUnit tests ([#97](https://github.com/cdimascio/dotenv-java/pull/97)) ([2de8a55](https://github.com/cdimascio/dotenv-java/commit/2de8a55))
* Redact malformed .env entries and lock in existing parser behavior ([#94](https://github.com/cdimascio/dotenv-java/pull/94)) ([e62c76c](https://github.com/cdimascio/dotenv-java/commit/e62c76c))
* Require explicit opt-in for Central uploads ([#91](https://github.com/cdimascio/dotenv-java/pull/91)) ([4dae3cc](https://github.com/cdimascio/dotenv-java/commit/4dae3cc))
* Separate quote scanning from delimiter and continuation checks ([#99](https://github.com/cdimascio/dotenv-java/pull/99)) ([5681c48](https://github.com/cdimascio/dotenv-java/commit/5681c48))
* Update Scorecard action to use GHCR ([#90](https://github.com/cdimascio/dotenv-java/pull/90)) ([b409bc1](https://github.com/cdimascio/dotenv-java/commit/b409bc1))

## 3.2.1

* Fix matching single-quoted values retaining their quotes (thanks to Shubham Mohole, #89).

##  (2025-02-22)

* Allow duplicate keys for variables (#85) ([69c3d92](https://github.com/cdimascio/dotenv-java/commit/69c3d92)), closes [#85](https://github.com/cdimascio/dotenv-java/issues/85)
* Cmd/melegati ml (#79) ([6d67cbf](https://github.com/cdimascio/dotenv-java/commit/6d67cbf)), closes [#79](https://github.com/cdimascio/dotenv-java/issues/79)
* Handling real multi line entries. (#78) ([f3c43ec](https://github.com/cdimascio/dotenv-java/commit/f3c43ec)), closes [#78](https://github.com/cdimascio/dotenv-java/issues/78)
* Update build workflow to upload JaCoCo code coverage report to https://codacy.com (#54) ([655d880](https://github.com/cdimascio/dotenv-java/commit/655d880)), closes [#54](https://github.com/cdimascio/dotenv-java/issues/54)
* update README and CONTRIBUTING (#76) ([bd434e1](https://github.com/cdimascio/dotenv-java/commit/bd434e1)), closes [#76](https://github.com/cdimascio/dotenv-java/issues/76)
* use Scanner constructor supported since Android Api Level 1 and add tests for UTF-8 values (#86) ([dde80ff](https://github.com/cdimascio/dotenv-java/commit/dde80ff)), closes [#86](https://github.com/cdimascio/dotenv-java/issues/86)
* v3.1.0 (#80) ([f9989e1](https://github.com/cdimascio/dotenv-java/commit/f9989e1)), closes [#80](https://github.com/cdimascio/dotenv-java/issues/80)



##  (2024-12-15)

* Cmd/melegati ml (#79) ([6d67cbf](https://github.com/cdimascio/dotenv-java/commit/6d67cbf)), closes [#79](https://github.com/cdimascio/dotenv-java/issues/79)
* Handling real multi line entries. (#78) ([f3c43ec](https://github.com/cdimascio/dotenv-java/commit/f3c43ec)), closes [#78](https://github.com/cdimascio/dotenv-java/issues/78)
* Update build workflow to upload JaCoCo code coverage report to https://codacy.com (#54) ([655d880](https://github.com/cdimascio/dotenv-java/commit/655d880)), closes [#54](https://github.com/cdimascio/dotenv-java/issues/54)
* update README and CONTRIBUTING (#76) ([bd434e1](https://github.com/cdimascio/dotenv-java/commit/bd434e1)), closes [#76](https://github.com/cdimascio/dotenv-java/issues/76)



##  (2024-09-01)

* Delete .github/workflows/codeql.yml (#71) ([c52803f](https://github.com/cdimascio/dotenv-java/commit/c52803f)), closes [#71](https://github.com/cdimascio/dotenv-java/issues/71) [#70](https://github.com/cdimascio/dotenv-java/issues/70) [#69](https://github.com/cdimascio/dotenv-java/issues/69)
* fix javadoc target (#72) ([8c0b9c5](https://github.com/cdimascio/dotenv-java/commit/8c0b9c5)), closes [#72](https://github.com/cdimascio/dotenv-java/issues/72)
* fixes #63 string oob with ignore malformed (#74) ([4e23eda](https://github.com/cdimascio/dotenv-java/commit/4e23eda)), closes [#63](https://github.com/cdimascio/dotenv-java/issues/63) [#74](https://github.com/cdimascio/dotenv-java/issues/74)
* update CHANGELOG.md ([0fdabfd](https://github.com/cdimascio/dotenv-java/commit/0fdabfd))
* Update codeql.yml (#70) ([1966f4f](https://github.com/cdimascio/dotenv-java/commit/1966f4f)), closes [#70](https://github.com/cdimascio/dotenv-java/issues/70)
* update CONTRIBUTING.md to include signed artifact github upload (#73) ([d216732](https://github.com/cdimascio/dotenv-java/commit/d216732)), closes [#73](https://github.com/cdimascio/dotenv-java/issues/73)
* update integrates OpenSSF badging details into README and CONTRIBUTING (#75) ([ba7ec54](https://github.com/cdimascio/dotenv-java/commit/ba7ec54)), closes [#75](https://github.com/cdimascio/dotenv-java/issues/75) [#63](https://github.com/cdimascio/dotenv-java/issues/63)
* Update README.md (#69) ([7870e4f](https://github.com/cdimascio/dotenv-java/commit/7870e4f)), closes [#69](https://github.com/cdimascio/dotenv-java/issues/69)



##  (2024-09-01)

* [StepSecurity] Apply security best practices (#66) ([f50dd1b](https://github.com/cdimascio/dotenv-java/commit/f50dd1b)), closes [#66](https://github.com/cdimascio/dotenv-java/issues/66)
* Add support from reading from jimfs in-memory FS (#60) ([0c5642e](https://github.com/cdimascio/dotenv-java/commit/0c5642e)), closes [#60](https://github.com/cdimascio/dotenv-java/issues/60)
* Create SECURITY.md (#65) ([162a574](https://github.com/cdimascio/dotenv-java/commit/162a574)), closes [#65](https://github.com/cdimascio/dotenv-java/issues/65)
* update CONTRIBUTING.md ([6d60f39](https://github.com/cdimascio/dotenv-java/commit/6d60f39))
* Update CONTRIBUTING.md (#67) ([158a525](https://github.com/cdimascio/dotenv-java/commit/158a525)), closes [#67](https://github.com/cdimascio/dotenv-java/issues/67)
* update pom.xml ([aa8d1d5](https://github.com/cdimascio/dotenv-java/commit/aa8d1d5))
* v3.0.1 ([c8bf7b0](https://github.com/cdimascio/dotenv-java/commit/c8bf7b0))
* docs: add manoelcampos as a contributor for code, test, and infra (#52) ([5b6c71d](https://github.com/cdimascio/dotenv-java/commit/5b6c71d)), closes [#52](https://github.com/cdimascio/dotenv-java/issues/52)



##  (2023-04-30)

* Adds support to Java 11 (#51) ([d586bd3](https://github.com/cdimascio/dotenv-java/commit/d586bd3)), closes [#51](https://github.com/cdimascio/dotenv-java/issues/51)
* v2.3.2 ([10d4f06](https://github.com/cdimascio/dotenv-java/commit/10d4f06))
* v3.0.0 ([2eaf6a5](https://github.com/cdimascio/dotenv-java/commit/2eaf6a5))



## <small>2.3.2 (2023-01-16)</small>

* Implements support for quoted values (#46) ([bbfbcfa](https://github.com/cdimascio/dotenv-java/commit/bbfbcfa)), closes [#46](https://github.com/cdimascio/dotenv-java/issues/46)
* update dependency ([c016121](https://github.com/cdimascio/dotenv-java/commit/c016121))
* Update README.md ([006fc25](https://github.com/cdimascio/dotenv-java/commit/006fc25))
* use v2.3.0 in example ([1261b9e](https://github.com/cdimascio/dotenv-java/commit/1261b9e))
* v2.3.2 ([fbc6186](https://github.com/cdimascio/dotenv-java/commit/fbc6186))
* v2.3.2 ([d318ce4](https://github.com/cdimascio/dotenv-java/commit/d318ce4))
* v2.3.2 ([6cb8616](https://github.com/cdimascio/dotenv-java/commit/6cb8616))



## <small>2.3.1 (2022-11-23)</small>

* Support trailing comments (#38) ([45f25e2](https://github.com/cdimascio/dotenv-java/commit/45f25e2)), closes [#38](https://github.com/cdimascio/dotenv-java/issues/38) [/github.com/bkeepers/dotenv/blob/master/lib/dotenv/parser.rb#L14-L30](https://github.com//github.com/bkeepers/dotenv/blob/master/lib/dotenv/parser.rb/issues/L14-L30)
* Update README.md ([74bbe2c](https://github.com/cdimascio/dotenv-java/commit/74bbe2c))
* Update README.md ([7166200](https://github.com/cdimascio/dotenv-java/commit/7166200))
* v2.3.1 ([abe4108](https://github.com/cdimascio/dotenv-java/commit/abe4108))
* docs: add c00ler as a contributor for code (#39) ([e52b498](https://github.com/cdimascio/dotenv-java/commit/e52b498)), closes [#39](https://github.com/cdimascio/dotenv-java/issues/39)
* docs: add dizney as a contributor for code, and doc (#41) ([6d1c1cf](https://github.com/cdimascio/dotenv-java/commit/6d1c1cf)), closes [#41](https://github.com/cdimascio/dotenv-java/issues/41)
* docs: add yassenb as a contributor for code (#40) ([4430c0f](https://github.com/cdimascio/dotenv-java/commit/4430c0f)), closes [#40](https://github.com/cdimascio/dotenv-java/issues/40)



## 2.3.0 (2022-11-23)

* add change log ([1817cd8](https://github.com/cdimascio/dotenv-java/commit/1817cd8))
* Ensure java 11 using enforcer plugin (#35) ([c2c69fc](https://github.com/cdimascio/dotenv-java/commit/c2c69fc)), closes [#35](https://github.com/cdimascio/dotenv-java/issues/35)
* Fix classpath relative-to-absolute conversion in DotenvReader (#27) ([6dc4c52](https://github.com/cdimascio/dotenv-java/commit/6dc4c52)), closes [#27](https://github.com/cdimascio/dotenv-java/issues/27)
* Fix license in the header (#34) ([d253407](https://github.com/cdimascio/dotenv-java/commit/d253407)), closes [#34](https://github.com/cdimascio/dotenv-java/issues/34)
* Fixed dangling kotlin-dotenv link at the README.md (#23) ([d5d886f](https://github.com/cdimascio/dotenv-java/commit/d5d886f)), closes [#23](https://github.com/cdimascio/dotenv-java/issues/23)
* Link Maven Central badge to the artifact page (#19) ([80c5cd6](https://github.com/cdimascio/dotenv-java/commit/80c5cd6)), closes [#19](https://github.com/cdimascio/dotenv-java/issues/19)
* Precompile and reuse regular expressions (#33) ([82cf585](https://github.com/cdimascio/dotenv-java/commit/82cf585)), closes [#33](https://github.com/cdimascio/dotenv-java/issues/33)
* Update CONTRIBUTING.md ([3b44b8a](https://github.com/cdimascio/dotenv-java/commit/3b44b8a))
* Update CONTRIBUTING.md ([cf7605a](https://github.com/cdimascio/dotenv-java/commit/cf7605a))
* Update CONTRIBUTING.md ([61488e0](https://github.com/cdimascio/dotenv-java/commit/61488e0))
* Update CONTRIBUTING.md ([ed5e545](https://github.com/cdimascio/dotenv-java/commit/ed5e545))
* update dep ([8793318](https://github.com/cdimascio/dotenv-java/commit/8793318))
* update doc ([5c607d7](https://github.com/cdimascio/dotenv-java/commit/5c607d7))
* Update Dotenv.java ([bd79cdd](https://github.com/cdimascio/dotenv-java/commit/bd79cdd))
* update gitignore ([02bcb73](https://github.com/cdimascio/dotenv-java/commit/02bcb73))
* update pom ([74945a5](https://github.com/cdimascio/dotenv-java/commit/74945a5))
* update poms ([2f57af8](https://github.com/cdimascio/dotenv-java/commit/2f57af8))
* update README ([4a04796](https://github.com/cdimascio/dotenv-java/commit/4a04796))
* update README ([5ffffe3](https://github.com/cdimascio/dotenv-java/commit/5ffffe3))
* Update README (#30) ([be31abb](https://github.com/cdimascio/dotenv-java/commit/be31abb)), closes [#30](https://github.com/cdimascio/dotenv-java/issues/30)
* Update README.md ([7c0e6f0](https://github.com/cdimascio/dotenv-java/commit/7c0e6f0))
* Update README.md ([428bc3c](https://github.com/cdimascio/dotenv-java/commit/428bc3c))
* Update README.md ([be128e9](https://github.com/cdimascio/dotenv-java/commit/be128e9))
* Update README.md ([3dab9c0](https://github.com/cdimascio/dotenv-java/commit/3dab9c0))
* Update README.md ([bdb3a55](https://github.com/cdimascio/dotenv-java/commit/bdb3a55))
* Update README.md ([51b5f2e](https://github.com/cdimascio/dotenv-java/commit/51b5f2e))
* Update README.md ([fc4e98a](https://github.com/cdimascio/dotenv-java/commit/fc4e98a))
* Update README.md ([393755c](https://github.com/cdimascio/dotenv-java/commit/393755c))
* Update README.md ([2c1eef7](https://github.com/cdimascio/dotenv-java/commit/2c1eef7))
* Update README.md ([505d39e](https://github.com/cdimascio/dotenv-java/commit/505d39e))
* Update README.md ([902c7b4](https://github.com/cdimascio/dotenv-java/commit/902c7b4))
* v2.2.2 ([4352c6a](https://github.com/cdimascio/dotenv-java/commit/4352c6a))
* v2.2.2 ([8103047](https://github.com/cdimascio/dotenv-java/commit/8103047))
* v2.2.4 ([5d60f3c](https://github.com/cdimascio/dotenv-java/commit/5d60f3c))
* v2.3.0 ([7398ee6](https://github.com/cdimascio/dotenv-java/commit/7398ee6))
* v2.3.0 change log ([b96165c](https://github.com/cdimascio/dotenv-java/commit/b96165c))
* v2.3.0 README update ([fb48486](https://github.com/cdimascio/dotenv-java/commit/fb48486))
* v3.0.1 ([dbf540c](https://github.com/cdimascio/dotenv-java/commit/dbf540c))
* feat: add module info (#37) ([f69a9b3](https://github.com/cdimascio/dotenv-java/commit/f69a9b3)), closes [#37](https://github.com/cdimascio/dotenv-java/issues/37)
* docs: add alexbraga as a contributor for doc (#31) ([a279af3](https://github.com/cdimascio/dotenv-java/commit/a279af3)), closes [#31](https://github.com/cdimascio/dotenv-java/issues/31)
* docs: add Mooninaut as a contributor for code, test (#28) ([dd2999c](https://github.com/cdimascio/dotenv-java/commit/dd2999c)), closes [#28](https://github.com/cdimascio/dotenv-java/issues/28)
* docs: fix android code example (#36) ([7fc7794](https://github.com/cdimascio/dotenv-java/commit/7fc7794)), closes [#36](https://github.com/cdimascio/dotenv-java/issues/36)
* fix: remove unnecessary public modifier ([ec42ff5](https://github.com/cdimascio/dotenv-java/commit/ec42ff5))



## 2.2.0 (2020-10-15)

* java 8 compatibility improvements (#18) ([ca8916a](https://github.com/cdimascio/dotenv-java/commit/ca8916a)), closes [#18](https://github.com/cdimascio/dotenv-java/issues/18)



## 2.1.0 (2020-10-02)

* javadoc ([5a97210](https://github.com/cdimascio/dotenv-java/commit/5a97210))
* javadoc ([f2edab0](https://github.com/cdimascio/dotenv-java/commit/f2edab0))
* Javadoc (#7) ([1fd956c](https://github.com/cdimascio/dotenv-java/commit/1fd956c)), closes [#7](https://github.com/cdimascio/dotenv-java/issues/7)
* Set theme jekyll-theme-leap-day ([19d1c2f](https://github.com/cdimascio/dotenv-java/commit/19d1c2f))
* support for java 8 (#15) ([55d90af](https://github.com/cdimascio/dotenv-java/commit/55d90af)), closes [#15](https://github.com/cdimascio/dotenv-java/issues/15)
* Update README.md ([ceff5c5](https://github.com/cdimascio/dotenv-java/commit/ceff5c5))
* Update README.md ([d54bcf0](https://github.com/cdimascio/dotenv-java/commit/d54bcf0))
* Update README.md ([03175dc](https://github.com/cdimascio/dotenv-java/commit/03175dc))
* Update README.md ([7f32109](https://github.com/cdimascio/dotenv-java/commit/7f32109))
* Update README.md ([5a819cb](https://github.com/cdimascio/dotenv-java/commit/5a819cb))
* Update README.md ([04c565e](https://github.com/cdimascio/dotenv-java/commit/04c565e))
* Update README.md ([e8832d8](https://github.com/cdimascio/dotenv-java/commit/e8832d8))
* V2 (#12) ([ae3ac10](https://github.com/cdimascio/dotenv-java/commit/ae3ac10)), closes [#12](https://github.com/cdimascio/dotenv-java/issues/12)
* v2 (#9) ([0ad3100](https://github.com/cdimascio/dotenv-java/commit/0ad3100)), closes [#9](https://github.com/cdimascio/dotenv-java/issues/9)
* v2 docs (#10) ([40b4a9b](https://github.com/cdimascio/dotenv-java/commit/40b4a9b)), closes [#10](https://github.com/cdimascio/dotenv-java/issues/10)
* v2 docs (#11) ([e0ac2dc](https://github.com/cdimascio/dotenv-java/commit/e0ac2dc)), closes [#11](https://github.com/cdimascio/dotenv-java/issues/11)



## 1.1.0 (2020-09-20)

* (fix) exception message ([31c36ef](https://github.com/cdimascio/dotenv-java/commit/31c36ef))
* add logo ([2e07e9e](https://github.com/cdimascio/dotenv-java/commit/2e07e9e))
* add logo ([37ce47b](https://github.com/cdimascio/dotenv-java/commit/37ce47b))
* add logo ([3e8299a](https://github.com/cdimascio/dotenv-java/commit/3e8299a))
* add logo ([d065946](https://github.com/cdimascio/dotenv-java/commit/d065946))
* copy pom resource to target (#5) ([9543c45](https://github.com/cdimascio/dotenv-java/commit/9543c45)), closes [#5](https://github.com/cdimascio/dotenv-java/issues/5)
* generate javadoc (#6) ([1884dab](https://github.com/cdimascio/dotenv-java/commit/1884dab)), closes [#6](https://github.com/cdimascio/dotenv-java/issues/6)
* improve javadoc (#4) ([427ecea](https://github.com/cdimascio/dotenv-java/commit/427ecea)), closes [#4](https://github.com/cdimascio/dotenv-java/issues/4)
* provide DotenvEntry toString(), fix execption message, and add maven example (#3) ([5a4f1e4](https://github.com/cdimascio/dotenv-java/commit/5a4f1e4)), closes [#3](https://github.com/cdimascio/dotenv-java/issues/3)
* update contributing ([dc2c805](https://github.com/cdimascio/dotenv-java/commit/dc2c805))
* Update README.md ([939a41f](https://github.com/cdimascio/dotenv-java/commit/939a41f))
* Update README.md ([b8e5dfa](https://github.com/cdimascio/dotenv-java/commit/b8e5dfa))
* Update README.md ([5d5f8b3](https://github.com/cdimascio/dotenv-java/commit/5d5f8b3))
* Update README.md ([b580b0f](https://github.com/cdimascio/dotenv-java/commit/b580b0f))



## <small>1.0.2 (2020-09-19)</small>

* (fix) dotenv entries and entry filter ([b222562](https://github.com/cdimascio/dotenv-java/commit/b222562))
* add support for default value ([4c864db](https://github.com/cdimascio/dotenv-java/commit/4c864db))
* fix coveralls ([2390a2d](https://github.com/cdimascio/dotenv-java/commit/2390a2d))
* initial version ([4057ea1](https://github.com/cdimascio/dotenv-java/commit/4057ea1))
* openjdk 11 ([691e1c7](https://github.com/cdimascio/dotenv-java/commit/691e1c7))
* update ci ([ce1da38](https://github.com/cdimascio/dotenv-java/commit/ce1da38))
* update README ([8f84525](https://github.com/cdimascio/dotenv-java/commit/8f84525))
* Update README.md ([f43b283](https://github.com/cdimascio/dotenv-java/commit/f43b283))
* Update README.md ([24e19ac](https://github.com/cdimascio/dotenv-java/commit/24e19ac))
* Update README.md ([9f11cb9](https://github.com/cdimascio/dotenv-java/commit/9f11cb9))
* Update README.md ([941049c](https://github.com/cdimascio/dotenv-java/commit/941049c))
* Update README.md ([54b9332](https://github.com/cdimascio/dotenv-java/commit/54b9332))
* Update README.md ([50a56c3](https://github.com/cdimascio/dotenv-java/commit/50a56c3))
* Update README.md ([7efa1bc](https://github.com/cdimascio/dotenv-java/commit/7efa1bc))
* Update README.md ([0f37044](https://github.com/cdimascio/dotenv-java/commit/0f37044))
* Update README.md ([7f2cc4f](https://github.com/cdimascio/dotenv-java/commit/7f2cc4f))
* Update README.md ([af33e9c](https://github.com/cdimascio/dotenv-java/commit/af33e9c))



