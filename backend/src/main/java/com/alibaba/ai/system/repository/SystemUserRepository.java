package com.alibaba.ai.system.repository;

import com.alibaba.ai.system.entity.SystemUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemUserRepository extends JpaRepository<SystemUser, Long> {

    Optional<SystemUser> findByUsernameAndIsDeletedFalse(String username);

    Optional<SystemUser> findByEmailAndIsDeletedFalse(String email);

    List<SystemUser> findByIsDeletedFalse();

    List<SystemUser> findByRoleId(Long roleId);
}
