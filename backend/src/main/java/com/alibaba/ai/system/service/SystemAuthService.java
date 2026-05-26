package com.alibaba.ai.system.service;

import com.alibaba.ai.system.dto.UserDTO;
import com.alibaba.ai.system.entity.SystemUser;

import java.util.List;
import java.util.Map;

public interface SystemAuthService {

    Map<String, Object> login(String username, String password);

    void logout();

    Map<String, Object> getCurrentUser();

    SystemUser createUser(UserDTO userDTO);

    SystemUser updateUser(Long id, UserDTO userDTO);

    void deleteUser(Long id);

    SystemUser getUser(Long id);

    List<SystemUser> listUsers();

    void updateRole(Long userId, Long roleId);

    Map<String, Object> refreshToken(String refreshToken);
}
