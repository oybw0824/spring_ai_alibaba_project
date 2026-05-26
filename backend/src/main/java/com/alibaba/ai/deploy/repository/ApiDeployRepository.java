package com.alibaba.ai.deploy.repository;

import com.alibaba.ai.deploy.entity.ApiDeploy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApiDeployRepository extends JpaRepository<ApiDeploy, Long> {

    List<ApiDeploy> findByIsDeletedFalse();

    List<ApiDeploy> findByAgentIdAndIsDeletedFalse(Long agentId);

    List<ApiDeploy> findByStatusAndIsDeletedFalse(ApiDeploy.DeployStatus status);
}
