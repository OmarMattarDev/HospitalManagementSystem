
package com.hospital.workflow;

import com.hospital.service.PatientService;
import com.hospital.model.Patient;

import java.sql.Connection;
import java.sql.SQLException;

public class PatientWorkflow {

    private final PatientService patientService;

    public PatientWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.patientService = new PatientService(connection);
    }

    public Long registerPatient(Patient patient) throws SQLException {

        if (patient == null) {
            throw new IllegalArgumentException(
                    "Patient cannot be null."
            );
        }

        return patientService.addPatient(patient);
    }
}
