# ==========================================
# STAGE 1: Build the React Frontend
# ==========================================
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm install
COPY frontend/ ./
RUN npm run build

# ==========================================
# STAGE 2: Build the Spring Boot Backend
# ==========================================
FROM eclipse-temurin:17-jdk-jammy AS backend-build
WORKDIR /app/backend

# Copy Maven wrapper and POM
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

# Copy Java source code
COPY src ./src

# Create the static resources folder and copy the React build into it
RUN mkdir -p src/main/resources/static
COPY --from=frontend-build /app/frontend/dist/ ./src/main/resources/static/

# Package the application (this bundles the React frontend inside the Spring Boot JAR)
RUN ./mvnw clean package -DskipTests

# ==========================================
# STAGE 3: Run the Single Application
# ==========================================
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copy the final "Fat JAR" that contains both Backend and Frontend
COPY --from=backend-build /app/backend/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
