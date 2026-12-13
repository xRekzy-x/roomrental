FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY . .

RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests -Dmaven.compiler.proc=full

EXPOSE 8080

CMD ["java", "-jar", "target/roomrental-0.0.1-SNAPSHOT.jar"]