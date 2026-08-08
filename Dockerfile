FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY . .

RUN ./mvnw clean package -DskipTests

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "target/*.jar"]