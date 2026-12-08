
package com.hospital.workflow;

import com.hospital.model.Doctor;
import com.hospital.service.DoctorService;

import java.sql.Connection;
import java.sql.SQLException;

public class DoctorWorkflow {

    private final DoctorService doctorService;

    public DoctorWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.doctorService = new DoctorService(connection);
    }

    public Long registerDoctor(Doctor doctor) throws SQLException {

        if (doctor == null) {
            throw new IllegalArgumentException(
                    "Doctor cannot be null."
            );
        }

        return doctorService.addDoctor(doctor);
    }
}
