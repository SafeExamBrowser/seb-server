# The image of SEB Server, built from source: `docker build .` is the whole build, the same on a
# laptop and in the pipeline (image.yml, the shared build). The old tag build still uses
# docker/Dockerfile, which takes a jar built outside.
#
# This is the release line's own file: it keeps the JDK the line was cut with (21, as in
# .java-version) and the runtime of its docker/Dockerfile. development has its own.

# Build the jar
FROM maven:3.9.16-eclipse-temurin-21 AS builder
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
FROM eclipse-temurin:21-jre

# remove all eMudhra trusts until the JDK vendor ships a fix
RUN keytool -delete -noprompt -trustcacerts -cacerts -alias "cn_emsign_root_ca__g1,o_emudhra_technologies_limited,ou_emsign_pki,c_in [jdk]" -storepass changeit

ENV SERVER_PORT="8080"
ENV JMX_PORT=
ENV JAVA_HEAP_MIN=
ENV JAVA_HEAP_MAX=

RUN groupadd --system spring && useradd --system --gid spring spring && mkdir /sebserver && chown spring:spring /sebserver
USER spring:spring

COPY --from=builder /build/target/seb-server-image.jar /sebserver/seb-server.jar

WORKDIR /sebserver

# JAVA_HEAP_MIN and JAVA_HEAP_MAX have to be set when the container starts. With JMX_PORT set, JMX
# is on as well: it then needs SEBSERVER_SECRET and /sebserver/config/jmx/jmxremote.access.
CMD if [ "x${JMX_PORT}" = "x" ] ; \
    then exec java \
        -Xms${JAVA_HEAP_MIN} \
        -Xmx${JAVA_HEAP_MAX} \
        -XX:-UseBASE64Intrinsics \
        -jar "seb-server.jar" \
        --spring.config.location=classpath:/config/,optional:file:/sebserver/config/spring/; \
    else echo "admin ${SEBSERVER_SECRET}" > jmxremote.password && chown spring:spring /sebserver/jmxremote.password && chmod 400 /sebserver/jmxremote.password && exec java \
        -Xms${JAVA_HEAP_MIN} \
        -Xmx${JAVA_HEAP_MAX} \
        -XX:-UseBASE64Intrinsics \
        -Dcom.sun.management.jmxremote \
        -Dcom.sun.management.jmxremote.port=${JMX_PORT} \
        -Dcom.sun.management.jmxremote.rmi.port=${JMX_PORT} \
        -Djava.rmi.server.hostname=localhost \
        -Dcom.sun.management.jmxremote.local.only=false \
        -Dcom.sun.management.jmxremote.ssl=false \
        -Dcom.sun.management.jmxremote.authenticate=true \
        -Dcom.sun.management.jmxremote.password.file=/sebserver/jmxremote.password \
        -Dcom.sun.management.jmxremote.access.file=/sebserver/config/jmx/jmxremote.access \
        -jar "seb-server.jar" \
        --spring.config.location=classpath:/config/,optional:file:/sebserver/config/spring/; \
fi

EXPOSE $SERVER_PORT $JMX_PORT
