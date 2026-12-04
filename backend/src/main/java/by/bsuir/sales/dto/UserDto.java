package by.bsuir.sales.dto;

public record UserDto(
        Integer id,
        String login,
        String fullName,
        String email,
        String role,
        Boolean isActive,
        Integer managerId,
        Integer departmentId,
        String departmentName,
        String position) {
}
