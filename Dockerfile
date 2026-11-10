# ===== BUILD =====
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Baixa dependências primeiro pra aproveitar cache
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia código e gera o .jar
COPY src ./src
RUN mvn clean package -DskipTests

# ===== RUNTIME =====
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copia apenas o jar gerado
COPY --from=build /app/target/*.jar app.jar

# Expõe a porta da API
EXPOSE 8080

# Sobe a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
