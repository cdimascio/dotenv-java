FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:d12a3d79b85cb6b75c728cb2af79ff8da963ed31155ce87771751b1caea3961c
COPY . $SRC/dotenv-java
WORKDIR $SRC/dotenv-java
COPY .clusterfuzzlite/build.sh $SRC/
