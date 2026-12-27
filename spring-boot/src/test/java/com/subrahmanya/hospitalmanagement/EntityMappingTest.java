package com.subrahmanya.hospitalmanagement;

import com.subrahmanya.hospitalmanagement.entity.Appointment;
import com.subrahmanya.hospitalmanagement.entity.Doctor;
import com.subrahmanya.hospitalmanagement.entity.Patient;
import com.subrahmanya.hospitalmanagement.repository.AppointmentRepository;
import com.subrahmanya.hospitalmanagement.repository.DoctorRepository;
import com.subrahmanya.hospitalmanagement.repository.PatientRepository;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityMappingTest {

    @Test
    void patientMappingUsesLegacyPatientColumns() throws Exception {
        assertEntityTable(Patient.class, "patients");

        assertColumn(Patient.class, "name", "NAME", false, 100);
        assertColumn(Patient.class, "age", "age", true, 255);
        assertColumn(Patient.class, "disease", "DISEASE", false, 100);
        assertIdentityGenerated(Patient.class, "id");
    }

    @Test
    void doctorMappingUsesLegacyDoctorColumns() throws Exception {
        assertEntityTable(Doctor.class, "doctors");

        assertColumn(Doctor.class, "name", "NAME", false, 100);
        assertColumn(Doctor.class, "specialization", "SPECIALIZATION", false, 100);
        assertIdentityGenerated(Doctor.class, "id");
    }

    @Test
    void appointmentMappingUsesLegacyRelationshipsAndLocalDate() throws Exception {
        assertEntityTable(Appointment.class, "appointments");

        Field patient = Appointment.class.getDeclaredField("patient");
        ManyToOne patientRelation = patient.getAnnotation(ManyToOne.class);
        JoinColumn patientColumn = patient.getAnnotation(JoinColumn.class);
        assertEquals(FetchType.LAZY, patientRelation.fetch());
        assertEquals("PATIENT_ID", patientColumn.name());
        assertTrue(patientColumn.nullable() == false);

        Field doctor = Appointment.class.getDeclaredField("doctor");
        ManyToOne doctorRelation = doctor.getAnnotation(ManyToOne.class);
        JoinColumn doctorColumn = doctor.getAnnotation(JoinColumn.class);
        assertEquals(FetchType.LAZY, doctorRelation.fetch());
        assertEquals("DOCTOR_ID", doctorColumn.name());
        assertTrue(doctorColumn.nullable() == false);

        Field appointmentDate = Appointment.class.getDeclaredField("appointmentDate");
        Column dateColumn = appointmentDate.getAnnotation(Column.class);
        assertEquals(LocalDate.class, appointmentDate.getType());
        assertEquals("appointment_date", dateColumn.name());
        assertIdentityGenerated(Appointment.class, "id");
    }

    @Test
    void repositoriesExposeJpaRepositoryAndDerivedAppointmentQueries() throws Exception {
        assertTrue(JpaRepository.class.isAssignableFrom(PatientRepository.class));
        assertTrue(JpaRepository.class.isAssignableFrom(DoctorRepository.class));
        assertTrue(JpaRepository.class.isAssignableFrom(AppointmentRepository.class));

        Method patientQuery = AppointmentRepository.class
                .getMethod("findByPatient_Id", Integer.class);
        Method doctorQuery = AppointmentRepository.class
                .getMethod("findByDoctor_Id", Integer.class);

        assertEquals(java.util.List.class, patientQuery.getReturnType());
        assertEquals(java.util.List.class, doctorQuery.getReturnType());
        assertJpaEntityType(PatientRepository.class, Patient.class);
        assertJpaEntityType(DoctorRepository.class, Doctor.class);
        assertJpaEntityType(AppointmentRepository.class, Appointment.class);
    }

    private static void assertEntityTable(Class<?> type, String tableName) {
        assertTrue(type.isAnnotationPresent(Entity.class));
        assertEquals(tableName, type.getAnnotation(Table.class).name());
    }

    private static void assertColumn(
            Class<?> type,
            String fieldName,
            String columnName,
            boolean nullable,
            int length
    ) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        Column column = field.getAnnotation(Column.class);
        assertEquals(columnName, column.name());
        assertEquals(nullable, column.nullable());
        if (length != 255) {
            assertEquals(length, column.length());
        }
    }

    private static void assertIdentityGenerated(Class<?> type, String fieldName)
            throws Exception {
        Field field = type.getDeclaredField(fieldName);
        GeneratedValue generatedValue = field.getAnnotation(GeneratedValue.class);
        assertEquals(GenerationType.IDENTITY, generatedValue.strategy());
    }

    private static void assertJpaEntityType(Class<?> repository, Class<?> entity) {
        Type[] interfaces = repository.getGenericInterfaces();
        ParameterizedType jpaInterface = (ParameterizedType) interfaces[0];
        assertEquals(entity, jpaInterface.getActualTypeArguments()[0]);
    }
}
