
package com.hospital.service;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import com.hospital.model.enums.BloodType;
import com.hospital.model.enums.Gender;
import com.hospital.workflow.WorkflowTransaction;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class PatientService {

    private final Connection connection;
    private final PatientDAO patientDAO;

    public PatientService(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null.");
        }

        this.connection = connection;
        this.patientDAO = new PatientDAO(connection);
    }

    public Long addPatient(Patient patient) throws SQLException {
        validatePatient(patient);

        return WorkflowTransaction.execute(
                connection,
                () -> patientDAO.addPatient(patient)
        );
    }

    public Patient getPatientById(Long patientId) throws SQLException {
        validateId(patientId, "Patient ID");
        return patientDAO.getPatientById(patientId);
    }

    public List<Patient> getAllPatients() throws SQLException {
        return patientDAO.getAllPatients();
    }

    public boolean updatePatient(Patient patient) throws SQLException {
        validatePatient(patient);
        validateId(patient.getPersonId(), "Patient ID");

        return WorkflowTransaction.execute(
                connection,
                () -> patientDAO.updatePatient(patient)
        );
    }

    public boolean deletePatient(Long patientId) throws SQLException {
        validateId(patientId, "Patient ID");

        return WorkflowTransaction.execute(
                connection,
                () -> patientDAO.deletePatient(patientId)
        );
    }

    public List<Patient> getPatientsByBloodType(BloodType bloodType)
            throws SQLException {

        if (bloodType == null) {
            throw new IllegalArgumentException("Blood type cannot be null.");
        }

        return getAllPatients().stream()
                .filter(patient -> patient.getBloodType() == bloodType)
                .toList();
    }

    public List<Patient> getPatientsByGender(Gender gender)
            throws SQLException {

        if (gender == null) {
            throw new IllegalArgumentException("Gender cannot be null.");
        }

        return getAllPatients().stream()
                .filter(patient -> patient.getGender() == gender)
                .toList();
    }

    public List<Patient> getPatientsSortedByName() throws SQLException {
        return getAllPatients().stream()
                .sorted(
                        Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER)
                                .thenComparing(Patient::getFirstName, String.CASE_INSENSITIVE_ORDER)
                )
                .toList();
    }

    private void validatePatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
    }
}
