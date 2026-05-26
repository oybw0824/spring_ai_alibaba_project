package com.alibaba.ai.system.controller;

import com.alibaba.ai.system.dto.UserDTO;
import com.alibaba.ai.system.entity.SystemUser;
import com.alibaba.ai.system.service.SystemAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemAuthController {

    private final SystemAuthService systemAuthService;

    @PostMapping("/auth/login")
    public Map<String, Object> login(@RequestBody Map<String, String> credentials) {
        return systemAuthService.login(credentials.get("username"), credentials.get("password"));
    }

    @PostMapping("/auth/logout")
    public void logout() {
        systemAuthService.logout();
    }

    @GetMapping("/auth/me")
    public Map<String, Object> getCurrentUser() {
        return systemAuthService.getCurrentUser();
    }

    @PostMapping("/users")
    public SystemUser createUser(@RequestBody UserDTO userDTO) {
        return systemAuthService.createUser(userDTO);
    }

    @PutMapping("/users/{id}")
    public SystemUser updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        return systemAuthService.updateUser(id, userDTO);
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        systemAuthService.deleteUser(id);
    }

    @GetMapping("/users/{id}")
    public SystemUser getUser(@PathVariable Long id) {
        return systemAuthService.getUser(id);
    }

    @GetMapping("/users")
    public List<SystemUser> listUsers() {
        return systemAuthService.listUsers();
    }

    @PutMapping("/users/{id}/role")
    public void updateRole(@PathVariable Long id, @RequestBody Map<String, Object> roleInfo) {
        systemAuthService.updateRole(id, (Long) roleInfo.get("roleId"));
    }

    @PostMapping("/auth/refresh")
    public Map<String, Object> refreshToken(@RequestBody Map<String, String> request) {
        return systemAuthService.refreshToken(request.get("refreshToken"));
    }
}
