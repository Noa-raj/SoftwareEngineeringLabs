package org.example;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private int code;
    private int credits;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lecturer_id", nullable = false)
    private Lecturer lecturer;

    @ManyToMany(mappedBy = "courses")
    private List<Student> students = new ArrayList<>();

    @OneToMany(mappedBy = "course")
    private List<Class> classes = new ArrayList<>();

    protected Course() {}

    public Course(String name, int code, int credits, Lecturer lecturer) {
        this.name = name;
        this.code = code;
        this.credits = credits;
        this.lecturer = lecturer;
        lecturer.getCourses().add(this);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCode() { return code; }
    public int getCredits() { return credits; }
    public Lecturer getLecturer() { return lecturer; }
    public List<Student> getStudents() { return students; }
    public List<Class> getClasses() { return classes; }
}
