package com.christy.springboot_masterclass;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import jakarta.persistence.EntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class StudentEnrollmentRelationshipTests {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private EntityManager entityManager;

    // Test 1: Save and retrieve a student's enrollments
    @Test
    void shouldSaveAndRetrieveStudentEnrollments() {

        // Create Grace
        Student student = new Student();
        student.name = "Grace";
        student.course = "General";
        student.level = "Beginner";

        studentRepository.save(student);

        // Create two enrollments for Grace
        Enrollment javaEnrollment = new Enrollment("Java", null);
        Enrollment pythonEnrollment = new Enrollment("Python", null);

        student.addEnrollment(javaEnrollment);
        student.addEnrollment(pythonEnrollment);

        enrollmentRepository.saveAll(
                List.of(javaEnrollment, pythonEnrollment)
        );

        // Retrieve Grace's enrollments
        List<Enrollment> enrollments =
                enrollmentRepository.findByStudent_Id(student.id);

        // Verify the results
        assertThat(enrollments).hasSize(2);
        assertThat(enrollments)
                .extracting(enrollment -> enrollment.course)
                .containsExactlyInAnyOrder("Java", "Python");

        // Reload Grace from the database
        entityManager.flush(); // Sends pending database changes to the database
        entityManager.clear(); // Removes managed entities from JPA's persistence context, so the next retrieval loads a fresh entity

        Student retrievedStudent = studentRepository
                .findById(student.id)
                .orElseThrow();

        // Verify the Student side of the relationship
        assertThat(retrievedStudent.enrollments).hasSize(2);
    }

    // Test 2: Move an enrollment from one student to another
    @Test
    void shouldMoveEnrollmentFromOneStudentToAnother() {

        // Create Grace
        Student grace = new Student();
        grace.name = "Grace";
        grace.course = "General";
        grace.level = "Beginner";

        studentRepository.save(grace);

        // Create Michael
        Student michael = new Student();
        michael.name = "Michael";
        michael.course = "General";
        michael.level = "Advanced";

        studentRepository.save(michael);

        // Create an enrollment for Grace
        Enrollment springEnrollment =
                new Enrollment("Spring Boot", null);

        grace.addEnrollment(springEnrollment);

        // Save the enrollment while it belongs to Grace
        enrollmentRepository.save(springEnrollment);

        entityManager.flush();

        // Move the enrollment to Michael
        michael.addEnrollment(springEnrollment);

        // Send the relationship change to the database
        entityManager.flush();

        // Clear Java's persistence context
        entityManager.clear();

        // Retrieve the enrollment again from the database
        Enrollment retrievedEnrollment = enrollmentRepository
                .findById(springEnrollment.id)
                .orElseThrow();

        // Verify that the database now associates it with Michael
        List<Enrollment> michaelsEnrollments =
                enrollmentRepository.findByStudent_Id(michael.id);

        assertThat(michaelsEnrollments)
                .extracting(enrollment -> enrollment.course)
                .contains("Spring Boot");
    }

    @Test
    void shouldNotAddSameEnrollmentTwice() {

        Student grace = new Student();
        grace.name = "Grace";
        grace.course = "General";
        grace.level = "Beginner";

        Enrollment javaEnrollment =
                new Enrollment("Java", null);

        grace.addEnrollment(javaEnrollment);
        grace.addEnrollment(javaEnrollment);

        assertThat(grace.enrollments).hasSize(1);
    }

}