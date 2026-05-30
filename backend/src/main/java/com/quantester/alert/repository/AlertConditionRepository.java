package com.quantester.alert.repository;

import com.quantester.alert.domain.AlertCondition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertConditionRepository extends JpaRepository<AlertCondition, Long>, AlertConditionRepositoryCustom {
}
