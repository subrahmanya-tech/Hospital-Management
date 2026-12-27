package com.subrahmanya.hospitalmanagement.service;

import com.subrahmanya.hospitalmanagement.dto.PatientRequest;
import com.subrahmanya.hospitalmanagement.dto.PatientResponse;
import com.subrahmanya.hospitalmanagement.entity.Patient;
import com.subrahmanya.hospitalmanagement.exception.DatabaseConflictException;
import com.subrahmanya.hospitalmanagement.exception.ResourceNotFoundException;
import com.subrahmanya.hospitalmanagement.repository.AppointmentRepository;
import com.subrahmanya.hospitalmanagement.repository.PatientRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public PatientService(
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository
    ) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public PatientResponse createPatient(PatientRequest request) {
        Patient patient = new Patient(
                request.getName(),
                request.getAge(),
                request.getDisease()
        );

        Patient savedPatient = patientRepository.save(patient);
        return toResponse(savedPatient);
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Integer id) {
        Patient patient = findPatient(id);
        return toResponse(patient);
    }

    @Transactional
    public PatientResponse updatePatient(
            Integer id,
            PatientRequest request
    ) {
        Patient patient = findPatient(id);
        patient.setName(request.getName());
        patient.setAge(request.getAge());
        patient.setDisease(request.getDisease());

        return toResponse(patientRepository.save(patient));
    }

    @Transactional
    public void deletePatient(Integer id) {
        findPatient(id);

        if (!appointmentRepository.findByPatient_Id(id).isEmpty()) {
            throw new DatabaseConflictException(
                    "Patient cannot be deleted because existing appointments reference this patient."
            );
        }

        try {
            patientRepository.deleteById(id);
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseConflictException(
                    "Patient cannot be deleted because related records exist."
            );
        }
    }

    private Patient findPatient(Integer id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with id: " + id
                ));
    }

    private PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getName(),
                patient.getAge(),
                patient.getDisease()
        );
    }
}
