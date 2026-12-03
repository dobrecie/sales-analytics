package by.bsuir.sales.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDto {
    private Integer id;
    private String login;
    private String fullName;
    private String email;
    private String role;
    private Boolean isActive;
}