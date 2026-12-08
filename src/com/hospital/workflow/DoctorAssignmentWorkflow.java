
package com.hospital.workflow;

import com.hospital.model.Admission;
import com.hospital.model.Doctor;
import com.hospital.model.DoctorAssignment;
import com.hospital.model.enums.AdmissionStatus;
import com.hospital.service.AdmissionService;
import com.hospital.service.DoctorAssignmentService;
import com.hospital.service.DoctorService;

import java.sql.Connection;
import java.sql.SQLException;

public class DoctorAssignmentWorkflow {

    private final DoctorAssignmentService doctorAssignmentService;
    private final DoctorService doctorService;
    private final AdmissionService admissionService;

    public DoctorAssignmentWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.doctorAssignmentService = new DoctorAssignmentService(connection);
        this.doctorService = new DoctorService(connection);
        this.admissionService = new AdmissionService(connection);
    }

    public Long assignDoctor(DoctorAssignment assignment)
            throws SQLException {

        if (assignment == null) {
            throw new IllegalArgumentException(
                    "Doctor assignment cannot be null."
            );
        }

        Doctor doctor =
                doctorService.getDoctorById(assignment.getDoctorId());

        if (doctor == null) {
            throw new IllegalStateException(
                    "Doctor does not exist."
            );
        }

        if (!doctor.isActive()) {
            throw new IllegalStateException(
                    "Cannot assign an inactive doctor."
            );
        }

        Admission admission =
                admissionService.getAdmissionById(assignment.getAdmissionId());

        if (admission == null) {
            throw new IllegalStateException(
                    "Admission does not exist."
            );
        }

        AdmissionStatus status = admission.getStatus();

        if (status != AdmissionStatus.ADMITTED
                && status != AdmissionStatus.ICU) {

            throw new IllegalStateException(
                    "Cannot assign a doctor to an inactive admission."
            );
        }

        return doctorAssignmentService.addAssignment(assignment);
    }

    public boolean releaseDoctor(Long assignmentId)
            throws SQLException {

        validateId(assignmentId, "Assignment ID");

        return doctorAssignmentService.releaseAssignment(assignmentId);
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
    }
}
