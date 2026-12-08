
package com.hospital.workflow;

import com.hospital.model.Department;
import com.hospital.service.DepartmentService;

import java.sql.Connection;
import java.sql.SQLException;

public class DepartmentWorkflow {

    private final DepartmentService departmentService;

    public DepartmentWorkflow(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.departmentService = new DepartmentService(connection);
    }

    public Long createDepartment(Department department)
            throws SQLException {

        if (department == null) {
            throw new IllegalArgumentException(
                    "Department cannot be null."
            );
        }

        return departmentService.addDepartment(department);
    }
}
