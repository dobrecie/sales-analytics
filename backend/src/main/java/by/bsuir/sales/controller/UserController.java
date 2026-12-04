package by.bsuir.sales.controller;

import by.bsuir.sales.dto.CreateUserRequest;
import by.bsuir.sales.dto.UpdateUserRequest;
import by.bsuir.sales.dto.UserDto;
import by.bsuir.sales.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Учётные записи. Доступ — только ADMIN (настроено в SecurityConfig по префиксу /api/admin). */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<UserDto> getUsers() {
        return userService.getAllUsers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @PutMapping("/{id}")
    public UserDto updateUser(@PathVariable Integer id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateUser(id, request);
    }

    @PatchMapping("/{id}/toggle-active")
    public UserDto toggleActive(@PathVariable Integer id) {
        return userService.toggleActive(id);
    }
}
