# Stage 1: build com Maven
# Usamos uma tag existente que inclui OpenJDK 17
FROM maven:3.8.8-eclipse-temurin-17 AS builder
WORKDIR /app
# Copia POM agregador e módulos
COPY pom.xml .
COPY persistence-sqlite/pom.xml persistence-sqlite/
COPY persistence-mongo/pom.xml persistence-mongo/
COPY integrator/pom.xml integrator/
# Copia todo o código fonte
COPY persistence-sqlite/src persistence-sqlite/src
COPY persistence-mongo/src persistence-mongo/src
COPY integrator/src integrator/src

# Compila e empacota sem testes
RUN mvn clean package -DskipTests

# Stage 2: runtime leve
FROM openjdk:17-jdk-slim
WORKDIR /app
# Copia o JAR gerado pelo builder
COPY --from=builder /app/integrator/target/integrator-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]