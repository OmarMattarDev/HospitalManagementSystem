
package com.hospital.service;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;
import com.hospital.dao.DepartmentDAO;
import com.hospital.workflow.WorkflowTransaction;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class DoctorService {

    private final Connection connection;
    private final DoctorDAO doctorDAO;
    private final DepartmentDAO departmentDAO;

    public DoctorService(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null.");
        }

        this.connection = connection;
        this.doctorDAO = new DoctorDAO(connection);
        this.departmentDAO = new DepartmentDAO(connection);
    }

    public Long addDoctor(Doctor doctor) throws SQLException {
        validateDoctor(doctor);
        validateDepartmentExists(doctor.getDepartmentId());

        if (doctorDAO.getDoctorByLicenseNumber(doctor.getLicenseNumber()) != null) {
            throw new IllegalStateException("A doctor with this license number already exists.");
        }

        return WorkflowTransaction.execute(
                connection,
                () -> doctorDAO.addDoctor(doctor)
        );
    }

    public Doctor getDoctorById(Long doctorId) throws SQLException {
        validateId(doctorId, "Doctor ID");
        return doctorDAO.getDoctorById(doctorId);
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        return doctorDAO.getAllDoctors();
    }

    public List<Doctor> getDoctorsByDepartment(Long departmentId)
            throws SQLException {

        validateId(departmentId, "Department ID");
        return doctorDAO.getDoctorsByDepartment(departmentId);
    }

    public boolean updateDoctor(Doctor doctor) throws SQLException {
        validateDoctor(doctor);
        validateId(doctor.getPersonId(), "Doctor ID");
        validateDepartmentExists(doctor.getDepartmentId());

        Doctor existingDoctor = doctorDAO.getDoctorByLicenseNumber(doctor.getLicenseNumber());

        if (existingDoctor != null && !existingDoctor.getPersonId().equals(doctor.getPersonId())) {
            throw new IllegalStateException("Another doctor with this license number already exists.");
        }

        return WorkflowTransaction.execute(
                connection,
                () -> doctorDAO.updateDoctor(doctor)
        );
    }

    public boolean deleteDoctor(Long doctorId) throws SQLException {
        validateId(doctorId, "Doctor ID");

        return WorkflowTransaction.execute(
                connection,
                () -> doctorDAO.deleteDoctor(doctorId)
        );
    }

    public List<Doctor> getActiveDoctors() throws SQLException {
        return getAllDoctors().stream()
                .filter(Doctor::isActive)
                .toList();
    }

    public List<Doctor> getDoctorsSortedByConsultationFee()
            throws SQLException {

        return getAllDoctors().stream()
                .sorted(Comparator.comparing(Doctor::getConsultationFee))
                .toList();
    }

    public List<Doctor> getDoctorsBySpecialization(String specialization)
            throws SQLException {

        if (specialization == null || specialization.isBlank()) {
            throw new IllegalArgumentException(
                    "Specialization cannot be empty."
            );
        }

        return getAllDoctors().stream()
                .filter(doctor ->
                        doctor.getSpecialization() != null
                                && doctor.getSpecialization()
                                .equalsIgnoreCase(specialization.trim())
                )
                .toList();
    }

    private void validateDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null.");
        }
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
    }

    private void validateDepartmentExists(Long departmentId) throws SQLException {
        if (departmentId != null && departmentDAO.getDepartmentById(departmentId) == null) {
            throw new IllegalStateException("Department does not exist.");
        }
    }
}
