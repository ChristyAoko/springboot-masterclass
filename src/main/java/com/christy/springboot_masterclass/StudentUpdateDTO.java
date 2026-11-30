package com.christy.springboot_masterclass;

import jakarta.validation.constraints.NotBlank;

public class StudentUpdateDTO {

    // Validated data for a PUT request
    @NotBlank(message = "Name cannot be empty!")
    private String name;

    @NotBlank(message = "Course cannot be empty!")
    private String course;

    @NotBlank(message = "Level cannot be empty!")
    private String level;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}
