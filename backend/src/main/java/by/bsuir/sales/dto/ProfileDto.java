package by.bsuir.sales.dto;

import java.time.LocalDate;

public record ProfileDto(
        Integer id,
        String login,
        String fullName,
        String email,
        String role,
        Integer managerId,
        String departmentName,
        String position,
        LocalDate hireDate) {
}
