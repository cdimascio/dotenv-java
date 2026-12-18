FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:5c6be8666d498c3b7bc7ae51383d11ad92790e30d2e657659289013a072c1aeb
COPY . $SRC/dotenv-java
WORKDIR $SRC/dotenv-java
COPY .clusterfuzzlite/build.sh $SRC/
