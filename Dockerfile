# Étape 1 : Construction de l'application
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

# Copier les fichiers Maven pour mettre en cache les dépendances
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -B

# Copier le code source et compiler
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Étape 2 : Image d'exécution légère
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Créer un dossier pour la persistance locale si mode H2
RUN mkdir -p /app/data

# Copier l'exécutable compilé
COPY --from=build /app/target/gestion-eau-*.jar app.jar

# Configuration des variables d'environnement
ENV PORT=8080
ENV SPRING_PROFILES_ACTIVE=dev

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
