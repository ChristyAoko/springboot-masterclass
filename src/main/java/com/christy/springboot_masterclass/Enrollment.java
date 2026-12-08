package com.christy.springboot_masterclass;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "enrollments")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public int id;

    @NotBlank(message = "Course cannot be empty!")
    @Column(nullable = false)
    public String course;

    // Tells JPA that many enrollments can belong to 1 student
    @ManyToOne(fetch = FetchType.LAZY)  // Delays loading the associated student until it is needed
    @JoinColumn(name = "student_id", nullable = false)  // Specifies the foreign-key column
    public Student student;

    // Constructors
    // Required by JPA to create an Enrollment object when reading it from the dB
    public Enrollment() {
    }

    // Used when creating an enrollment
    public Enrollment(String course, Student student) {
        this.course = course;
        this.student = student;
    }
}
