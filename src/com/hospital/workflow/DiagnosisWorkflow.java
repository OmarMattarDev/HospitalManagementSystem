
package com.hospital.workflow;

import com.hospital.model.Diagnosis;
import com.hospital.service.DiagnosisService;

import java.sql.Connection;
import java.sql.SQLException;

public class DiagnosisWorkflow {

    private final DiagnosisService diagnosisService;

    public DiagnosisWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.diagnosisService = new DiagnosisService(connection);
    }

    public Long addDiagnosis(Diagnosis diagnosis)
            throws SQLException {

        if (diagnosis == null) {
            throw new IllegalArgumentException(
                    "Diagnosis cannot be null."
            );
        }

        return diagnosisService.addDiagnosis(diagnosis);
    }
}
