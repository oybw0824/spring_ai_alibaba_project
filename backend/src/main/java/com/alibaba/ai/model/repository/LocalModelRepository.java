package com.alibaba.ai.model.repository;

import com.alibaba.ai.model.entity.LocalModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocalModelRepository extends JpaRepository<LocalModel, Long> {

    List<LocalModel> findByIsDeletedFalse();

    List<LocalModel> findByIsEnabledTrueAndIsDeletedFalse();

    List<LocalModel> findByModelType(LocalModel.ModelType modelType);

    List<LocalModel> findByStatus(LocalModel.ModelStatus status);
}
