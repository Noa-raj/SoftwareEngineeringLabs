# Lab 8 – University course management

Java 17+ and MySQL 8 are required to run the application. Maven is only required to build it from source.

Create the database in MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS myFirstDataBase;
```

Hibernate recreates the lab tables on each run. Use a dedicated database for this exercise.

From a terminal in the repository root, enter the Lab8 directory and run the included JAR without Maven:

```
cd Lab8
java -jar jars\Lab8.jar
```

To build and run the latest source instead, install Maven and make sure `mvn` is on your PATH, then run these commands from the `Lab8` directory:

```
mvn clean package
java -jar target\lab8-1.0-SNAPSHOT.jar
```

Alternatively, open the Lab8 directory in IntelliJ as a Maven project and use JDK 17 or 21. The included JAR does not automatically reflect changes to the source code.

Enter your local MySQL username (for example, root) and password when prompted. Press Enter at the username prompt to use softwareEngineering. For automated runs, set LAB8_DB_USERNAME and LAB8_DB_PASSWORD. The database URL is defined in src/main/resources/hibernate.properties.

Hibernate messages and SQL statements are written to `lab8-hibernate.log` in the directory where you run the program. The reports remain in the terminal. If the program fails, check the log for details.

The program saves 3 lecturers, 4 courses, 8 students and 12 classes, then reads the stored records and prints the four required reports.
