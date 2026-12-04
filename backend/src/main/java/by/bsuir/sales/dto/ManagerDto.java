package by.bsuir.sales.dto;

import java.time.LocalDate;

public record ManagerDto(
        Integer id,
        Integer userId,
        String login,
        String fullName,
        Integer departmentId,
        String departmentName,
        String position,
        LocalDate hireDate,
        Boolean isActive,
        Boolean userActive) {
}
