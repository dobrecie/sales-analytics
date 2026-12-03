package by.bsuir.sales.dto;

import lombok.Data;

@Data
public class CreateUserRequest {
    private String login;
    private String password;
    private String fullName;
    private String email;
    private String role; // ADMIN, HEAD, MANAGER
}