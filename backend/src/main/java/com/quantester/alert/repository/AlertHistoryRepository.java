package com.quantester.alert.repository;

import com.quantester.alert.domain.AlertHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertHistoryRepository extends JpaRepository<AlertHistory, Long> {
    List<AlertHistory> findTop20ByOrderByTriggeredAtDesc();
}
