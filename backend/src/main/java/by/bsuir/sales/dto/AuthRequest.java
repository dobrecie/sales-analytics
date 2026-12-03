package by.bsuir.sales.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String login;
    private String password;
}