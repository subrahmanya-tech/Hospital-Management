package com.subrahmanya.hospitalmanagement.service;

import com.subrahmanya.hospitalmanagement.dto.PatientRequest;
import com.subrahmanya.hospitalmanagement.dto.PatientResponse;
import com.subrahmanya.hospitalmanagement.entity.Patient;
import com.subrahmanya.hospitalmanagement.exception.DatabaseConflictException;
import com.subrahmanya.hospitalmanagement.exception.ResourceNotFoundException;
import com.subrahmanya.hospitalmanagement.repository.AppointmentRepository;
import com.subrahmanya.hospitalmanagement.repository.PatientRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    private PatientService patientService;

    @BeforeEach
    void setUp() {
        patientService = new PatientService(
                patientRepository,
                appointmentRepository
        );
    }

    @Test
    void createPatientReturnsGeneratedId() {
        PatientRequest request = new PatientRequest("Rahul", 21, "Fever");
        Patient saved = new Patient("Rahul", 21, "Fever");
        saved.setId(7);

        when(patientRepository.save(any(Patient.class))).thenReturn(saved);

        PatientResponse response = patientService.createPatient(request);

        assertEquals(7, response.getId());
        assertEquals("Rahul", response.getName());
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void getAllPatientsReturnsResponses() {
        Patient patient = new Patient("Rahul", 21, "Fever");
        patient.setId(7);
        when(patientRepository.findAll()).thenReturn(List.of(patient));

        List<PatientResponse> responses = patientService.getAllPatients();

        assertEquals(1, responses.size());
        assertEquals(7, responses.get(0).getId());
    }

    @Test
    void getPatientByIdReturnsResponse() {
        Patient patient = new Patient("Rahul", 21, "Fever");
        patient.setId(7);
        when(patientRepository.findById(7)).thenReturn(Optional.of(patient));

        PatientResponse response = patientService.getPatientById(7);

        assertEquals("Rahul", response.getName());
    }

    @Test
    void getPatientByIdThrowsWhenMissing() {
        when(patientRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> patientService.getPatientById(99)
        );
    }

    @Test
    void updatePatientUpdatesFields() {
        Patient patient = new Patient("Old Name", 20, "Cold");
        patient.setId(7);
        when(patientRepository.findById(7)).thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);

        PatientResponse response = patientService.updatePatient(
                7,
                new PatientRequest("New Name", 22, "Fever")
        );

        assertEquals("New Name", response.getName());
        assertEquals(22, response.getAge());
        assertEquals("Fever", response.getDisease());
    }

    @Test
    void deletePatientThrowsConflictWhenAppointmentsExist() {
        Patient patient = new Patient("Rahul", 21, "Fever");
        patient.setId(7);
        when(patientRepository.findById(7)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findByPatient_Id(7))
                .thenReturn(List.of(org.mockito.Mockito.mock(
                        com.subrahmanya.hospitalmanagement.entity.Appointment.class
                )));

        assertThrows(
                DatabaseConflictException.class,
                () -> patientService.deletePatient(7)
        );
    }

    @Test
    void deletePatientDeletesWhenNoAppointmentsExist() {
        Patient patient = new Patient("Rahul", 21, "Fever");
        patient.setId(7);
        when(patientRepository.findById(7)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findByPatient_Id(7))
                .thenReturn(Collections.emptyList());

        patientService.deletePatient(7);

        verify(patientRepository).deleteById(7);
    }

    @Test
    void patientRequestRejectsBlankNameAndInvalidAge() {
        PatientRequest request = new PatientRequest(" ", 0, "");

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            assertEquals(3, validator.validate(request).size());
        }
    }
}
