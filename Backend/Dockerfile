# Use Eclipse Temurin JDK 21 image
FROM eclipse-temurin:21-jdk-bullseye

# Create and set the working directory inside the container
WORKDIR /app

# Copy the Maven project files including Maven wrapper
COPY mvnw .
COPY .mvn ./.mvn
COPY ../pom.xml .
COPY src ./src

# Make the Maven wrapper executable
RUN chmod +x ./mvnw

# Build the application
RUN ./mvnw package -DskipTests

# Get the exact JAR file name and move it to a fixed location
RUN mv $(find target -name '*.jar') app.jar

# Expose the port the app runs on
EXPOSE 8080

# Run the application
CMD ["java", "-jar", "app.jar"]