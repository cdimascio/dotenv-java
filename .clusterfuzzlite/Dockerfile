FROM gcr.io/oss-fuzz-base/base-builder-jvm@sha256:1ef9292bf219468e44da4cff81642a9dc91674d52ed9ff4401132ac1e577784d
COPY . $SRC/dotenv-java
WORKDIR $SRC/dotenv-java
COPY .clusterfuzzlite/build.sh $SRC/
