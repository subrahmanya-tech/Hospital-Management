package com.subrahmanya.hospitalmanagement.repository;

import com.subrahmanya.hospitalmanagement.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Integer> {
}
