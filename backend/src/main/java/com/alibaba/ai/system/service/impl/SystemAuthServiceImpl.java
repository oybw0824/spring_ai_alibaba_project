package com.alibaba.ai.system.service.impl;

import com.alibaba.ai.system.dto.UserDTO;
import com.alibaba.ai.system.entity.SystemUser;
import com.alibaba.ai.system.repository.SystemUserRepository;
import com.alibaba.ai.system.service.SystemAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SystemAuthServiceImpl implements SystemAuthService {

    private final SystemUserRepository systemUserRepository;

    @Override
    public Map<String, Object> login(String username, String password) {
        SystemUser user = systemUserRepository.findByUsernameAndIsDeletedFalse(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // 密码验证逻辑
        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", "mock-token");
        result.put("refreshToken", "mock-refresh-token");
        result.put("user", user);
        return result;
    }

    @Override
    public void logout() {
        // 登出逻辑
    }

    @Override
    public Map<String, Object> getCurrentUser() {
        Map<String, Object> user = new HashMap<>();
        user.put("id", 1L);
        user.put("username", "admin");
        user.put("realName", "Admin");
        return user;
    }

    @Override
    @Transactional
    public SystemUser createUser(UserDTO userDTO) {
        SystemUser user = new SystemUser();
        user.setUsername(userDTO.getUsername());
        user.setPassword(userDTO.getPassword());
        user.setRealName(userDTO.getRealName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setRoleId(userDTO.getRoleId());
        return systemUserRepository.save(user);
    }

    @Override
    @Transactional
    public SystemUser updateUser(Long id, UserDTO userDTO) {
        SystemUser user = systemUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRealName(userDTO.getRealName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setRoleId(userDTO.getRoleId());
        return systemUserRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        SystemUser user = systemUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsDeleted(true);
        systemUserRepository.save(user);
    }

    @Override
    public SystemUser getUser(Long id) {
        return systemUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public List<SystemUser> listUsers() {
        return systemUserRepository.findByIsDeletedFalse();
    }

    @Override
    @Transactional
    public void updateRole(Long userId, Long roleId) {
        SystemUser user = getUser(userId);
        user.setRoleId(roleId);
        systemUserRepository.save(user);
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", "new-mock-token");
        result.put("refreshToken", "new-mock-refresh-token");
        return result;
    }
}
