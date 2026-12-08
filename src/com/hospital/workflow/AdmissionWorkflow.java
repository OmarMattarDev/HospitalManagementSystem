
package com.hospital.workflow;

import com.hospital.model.Admission;
import com.hospital.model.DoctorAssignment;
import com.hospital.service.AdmissionService;
import com.hospital.service.DoctorAssignmentService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AdmissionWorkflow {

    private final Connection connection;
    private final AdmissionService admissionService;
    private final DoctorAssignmentService doctorAssignmentService;

    public AdmissionWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.connection = connection;
        this.admissionService = new AdmissionService(connection);
        this.doctorAssignmentService =
                new DoctorAssignmentService(connection);
    }

    public Long admitPatient(Admission admission)
            throws SQLException {

        if (admission == null) {
            throw new IllegalArgumentException(
                    "Admission cannot be null."
            );
        }

        return admissionService.addAdmission(admission);
    }

    public boolean dischargePatient(Long admissionId)
            throws SQLException {

        validateId(admissionId, "Admission ID");

        return WorkflowTransaction.execute(
                connection,
                () -> {

                    Admission admission =
                            admissionService.getAdmissionById(admissionId);

                    if (admission == null) {
                        throw new IllegalStateException(
                                "Admission does not exist."
                        );
                    }

                    admission.discharge();

                    boolean admissionUpdated =
                            admissionService.updateAdmission(admission);

                    if (!admissionUpdated) {
                        throw new SQLException(
                                "Failed to update admission."
                        );
                    }

                    List<DoctorAssignment> assignments =
                            doctorAssignmentService
                                    .getAssignmentsByAdmission(admissionId);

                    for (DoctorAssignment assignment : assignments) {

                        if (assignment.isActive()) {

                            doctorAssignmentService.releaseAssignment(
                                    assignment.getAssignmentId()
                            );
                        }
                    }

                    return true;
                }
        );
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
    }
}
