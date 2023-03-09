#
# Build stage
#
FROM docker.io/library/maven:3.8.6-openjdk-8 AS build
COPY settings.xml /root/.m2/settings.xml
COPY jdk8-nashorn /src
WORKDIR /src
RUN mvn clean package -Dmaven.test.skip=true

#
# Package stage
#
FROM docker.io/library/openjdk:8-oracle
COPY scripts /scripts
COPY --from=build /src/target/oracle-jdk8-nashorn-1.0-SNAPSHOT.jar /benchmark.jar
ENTRYPOINT ["java","-jar","/benchmark.jar"]
