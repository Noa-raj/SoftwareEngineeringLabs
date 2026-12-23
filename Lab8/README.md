# Lab 8 – University course management

Java 17+, Maven, Hibernate 5 and MySQL 8.

Create the database in MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS myFirstDataBase;
```

Open the Lab8 directory in IntelliJ as a Maven project and use JDK 17 or 21.

Build and run from this directory:

```
mvn clean package
java -jar target/lab8-1.0-SNAPSHOT.jar
```

Enter your local MySQL username (for example, root) and password when prompted. Press Enter at the username prompt to use softwareEngineering. For automated runs, set LAB8_DB_USERNAME and LAB8_DB_PASSWORD. The database URL is defined in src/main/resources/hibernate.properties.

Hibernate recreates the lab tables on each run. Use a dedicated database for this exercise.

The program saves 3 lecturers, 4 courses, 8 students and 12 classes, then reads the stored records and prints the four required reports.
