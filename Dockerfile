# The image of SEB Server, built from source: `docker build .` is the whole build, the same on a
# laptop and in the pipeline (image.yml, the shared build). The old tag build still uses
# docker/Dockerfile, which takes a jar built outside.

# Build the jar
FROM maven:3.9.16-eclipse-temurin-25 AS builder
WORKDIR /build

COPY pom.xml .
COPY src ./src

# The version the server reports (startup log, node id, the SEB setting originatorVersion). The
# pipeline passes <branch>-<sha>; without it it's the pom's own value.
ARG VERSION

# No tests: they run on the PR (pr.yml). build-version only names the jar, so the name doesn't
# depend on the version. The cache mount keeps the downloaded dependencies between local builds;
# a fresh builder, like the one on GitHub, downloads them every time.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B --no-transfer-progress package -Dmaven.test.skip=true -Dbuild-version=image \
        ${VERSION:+"-Dsebserver-version=$VERSION"}

# Create final image
FROM eclipse-temurin:25-jre

ENV SERVER_PORT="8080"

RUN groupadd --system spring && useradd --system --gid spring spring && mkdir /sebserver && chown spring:spring /sebserver
USER spring:spring

COPY --from=builder /build/target/seb-server-image.jar /sebserver/seb-server.jar

WORKDIR /sebserver

# JAVA_HEAP_MIN and JAVA_HEAP_MAX have to be set when the container starts.
CMD exec java \
        -Xms${JAVA_HEAP_MIN} \
        -Xmx${JAVA_HEAP_MAX} \
        -XX:-UseBASE64Intrinsics \
        -jar "seb-server.jar" \
        --spring.config.location=classpath:/config/,optional:file:/sebserver/config/spring/

EXPOSE $SERVER_PORT
