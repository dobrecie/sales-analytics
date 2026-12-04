package by.bsuir.sales.dto;

public record ClientDto(
        Integer id,
        String name,
        String unp,
        String contactInfo,
        Integer managerId,
        String managerName) {
}
