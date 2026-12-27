package com.subrahmanya.hospitalmanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class PatientRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Positive(message = "Age must be positive")
    @Max(value = 150, message = "Age must not exceed 150")
    private Integer age;

    @NotBlank(message = "Disease is required")
    @Size(max = 100, message = "Disease must not exceed 100 characters")
    private String disease;

    public PatientRequest() {
    }

    public PatientRequest(String name, Integer age, String disease) {
        this.name = name;
        this.age = age;
        this.disease = disease;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }
}
