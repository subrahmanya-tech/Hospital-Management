package com.subrahmanya.hospitalmanagement.repository;

import com.subrahmanya.hospitalmanagement.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    List<Appointment> findByPatient_Id(Integer patientId);

    List<Appointment> findByDoctor_Id(Integer doctorId);
}
