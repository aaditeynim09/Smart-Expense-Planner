package com.smartexpense.repository;

import com.smartexpense.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    List<Alert> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<Alert> findByUserIdAndIsReadOrderByCreatedAtDesc(Long userId, Boolean isRead);
    
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.user.id = :userId AND a.isRead = false")
    Long countUnreadAlertsByUserId(@Param("userId") Long userId);
    
    List<Alert> findByUserIdAndAlertType(Long userId, String alertType);
}
