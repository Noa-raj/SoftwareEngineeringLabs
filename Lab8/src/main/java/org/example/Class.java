package org.example;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "classes")
public class Class {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private LocalDateTime dateTime;
    private int durationHours;
    private String classroom;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    protected Class() {}

    public Class(LocalDateTime dateTime, int durationHours, Course course, String classroom) {
        this.dateTime = dateTime;
        this.durationHours = durationHours;
        this.course = course;
        this.classroom = classroom;
        course.getClasses().add(this);
    }

    public int getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getDurationHours() { return durationHours; }
    public String getClassroom() { return classroom; }
    public Course getCourse() { return course; }
}
