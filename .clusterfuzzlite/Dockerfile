FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:568624fe11e9e43f73adb2a3dc009e704949540596cf5d0a54f2533ae0efbe09
COPY . $SRC/dotenv-java
WORKDIR $SRC/dotenv-java
COPY .clusterfuzzlite/build.sh $SRC/
