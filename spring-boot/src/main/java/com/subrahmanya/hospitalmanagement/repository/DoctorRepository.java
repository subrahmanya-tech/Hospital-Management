package com.subrahmanya.hospitalmanagement.repository;

import com.subrahmanya.hospitalmanagement.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Integer> {
}
