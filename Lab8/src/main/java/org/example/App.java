package org.example;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class App {
    private static final Logger SQL_LOGGER = Logger.getLogger("org.hibernate.SQL");

    private static SessionFactory getSessionFactory(String username, String password) {
        Configuration configuration = new Configuration();
        configuration.addAnnotatedClass(Student.class);
        configuration.addAnnotatedClass(Lecturer.class);
        configuration.addAnnotatedClass(Course.class);
        configuration.addAnnotatedClass(Class.class);
        configuration.setProperty("hibernate.show_sql", "false");
        if (username != null && !username.isBlank()) {
            configuration.setProperty("hibernate.connection.username", username);
        }
        configuration.setProperty("hibernate.connection.password", password);
        return configuration.buildSessionFactory();
    }

    private static void generateData(Session session) {
        List<Lecturer> lecturers = List.of(
                new Lecturer("Dana", "Levi", "Software Engineering", "dana@example.com"),
                new Lecturer("Amir", "Cohen", "Databases", "amir@example.com"),
                new Lecturer("Yael", "Bar", "Algorithms", "yael@example.com"));
        lecturers.forEach(session::save);

        List<Course> courses = List.of(
                new Course("Software Engineering", 2033140, 4, lecturers.get(0)),
                new Course("Databases", 2032100, 3, lecturers.get(1)),
                new Course("Algorithms", 2032200, 4, lecturers.get(2)),
                new Course("Object Oriented Programming", 2032300, 3, lecturers.get(0)));
        courses.forEach(session::save);

        String[] names = {"Noam", "Tamar", "Lior", "Maya", "Daniel", "Shira", "Amit", "Roni"};
        String[] surnames = {"Levi", "Bar", "Cohen", "Tal", "Shalev", "Mor", "Dayan", "Gal"};
        for (int i = 0; i < names.length; i++) {
            Student student = new Student(1001 + i, names[i], surnames[i],
                    names[i].toLowerCase(java.util.Locale.ROOT) + "@example.com");
            student.enroll(courses.get(i % courses.size()));
            student.enroll(courses.get((i + 1) % courses.size()));
            session.save(student);
        }

        LocalDateTime firstClass = LocalDateTime.of(2026, 1, 4, 9, 0);
        for (int i = 0; i < courses.size(); i++) {
            for (int week = 0; week < 3; week++) {
                session.save(new Class(firstClass.plusDays(i).plusWeeks(week).plusHours(2L * i),
                        2, courses.get(i), "Room " + (101 + i)));
            }
        }
    }

    private static void printData(Session session) {
        System.out.println("\nCourses:");
        List<Course> courses = session.createQuery("from Course", Course.class).getResultList();
        for (Course course : courses) {
            Lecturer lecturer = course.getLecturer();
            System.out.printf("ID: %d, Name: %s, Code: %d, Credits: %d, Lecturer: %s %s%n",
                    course.getId(), course.getName(), course.getCode(), course.getCredits(),
                    lecturer.getFirstName(), lecturer.getLastName());
        }

        System.out.println("\nStudents:");
        for (Student student : session.createQuery("from Student", Student.class).getResultList()) {
            System.out.printf("ID: %d, Student number: %d, Name: %s %s, Email: %s, Courses: %s%n",
                    student.getId(), student.getStudentNumber(), student.getFirstName(),
                    student.getLastName(), student.getEmail(),
                    student.getCourses().stream().map(Course::getName).toList());
        }

        System.out.println("\nClasses by course:");
        for (Course course : courses) {
            System.out.println(course.getName());
            for (Class lesson : course.getClasses()) {
                System.out.printf("ID: %d, Date and time: %s, Duration: %d hours, Classroom: %s%n",
                        lesson.getId(), lesson.getDateTime(), lesson.getDurationHours(), lesson.getClassroom());
            }
        }

        System.out.println("\nLecturers:");
        for (Lecturer lecturer : session.createQuery("from Lecturer", Lecturer.class).getResultList()) {
            System.out.printf("ID: %d, Name: %s %s, Specialization: %s, Email: %s, Course count: %d%n",
                    lecturer.getId(), lecturer.getFirstName(), lecturer.getLastName(),
                    lecturer.getSpecialization(), lecturer.getEmail(), lecturer.getCourses().size());
        }
    }

    public static void main(String[] args) throws IOException {
        System.setProperty("org.jboss.logging.provider", "jdk");
        Logger hibernateLogger = Logger.getLogger("org.hibernate");
        boolean failed = false;
        FileHandler logFile = new FileHandler("lab8-hibernate.log", true);
        try {
            logFile.setFormatter(new SimpleFormatter());
            logFile.setLevel(Level.FINE);
            hibernateLogger.addHandler(logFile);
            hibernateLogger.setUseParentHandlers(false);
            hibernateLogger.setLevel(Level.INFO);
            SQL_LOGGER.setLevel(Level.FINE);
            run();
        } catch (RuntimeException exception) {
            hibernateLogger.log(Level.SEVERE, "Lab8 failed", exception);
            System.err.println("Lab8 failed. See lab8-hibernate.log for details.");
            failed = true;
        } finally {
            hibernateLogger.removeHandler(logFile);
            logFile.close();
        }
        if (failed) {
            System.exit(1);
        }
    }

    private static void run() {
        String username = System.getenv("LAB8_DB_USERNAME");
        String password = System.getenv("LAB8_DB_PASSWORD");
        java.util.Scanner scanner = null;
        if (password == null && username == null) {
            if (System.console() != null) {
                username = System.console().readLine("MySQL username (Enter for softwareEngineering): ");
            } else {
                scanner = new java.util.Scanner(System.in);
                System.out.print("MySQL username (Enter for softwareEngineering): ");
                username = scanner.nextLine();
            }
        }
        if (password == null) {
            if (System.console() != null) {
                password = new String(System.console().readPassword("MySQL password: "));
            } else {
                System.out.print("MySQL password: ");
                if (scanner == null) {
                    scanner = new java.util.Scanner(System.in);
                }
                password = scanner.nextLine();
            }
        }

        try (SessionFactory factory = getSessionFactory(username, password)) {
            try (Session session = factory.openSession()) {
                Transaction transaction = session.beginTransaction();
                try {
                    generateData(session);
                    transaction.commit();
                } catch (RuntimeException exception) {
                    transaction.rollback();
                    throw exception;
                }
            }
            try (Session session = factory.openSession()) {
                Transaction transaction = session.beginTransaction();
                try {
                    printData(session);
                    transaction.commit();
                } catch (RuntimeException exception) {
                    transaction.rollback();
                    throw exception;
                }
            }
        }
    }
}
