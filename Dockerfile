# Multi-stage build for Coffeee (Java 17 + Tomcat 9, hardened non-root)
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

FROM tomcat:9.0-jdk17-temurin
ENV UPLOAD_DIR=/var/coffeee-uploads

RUN groupadd -r tomcat && useradd -r -g tomcat -d /usr/local/tomcat -s /sbin/nologin tomcat \
    && rm -rf /usr/local/tomcat/webapps/* \
    && mkdir -p /var/coffeee-uploads \
    && chown -R tomcat:tomcat /usr/local/tomcat /var/coffeee-uploads

COPY --from=build --chown=tomcat:tomcat /app/target/coffeee.war /usr/local/tomcat/webapps/ROOT.war

USER tomcat
EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=5s --start-period=25s --retries=3 \
  CMD curl -fsS http://localhost:8080/health || exit 1

CMD ["catalina.sh", "run"]
