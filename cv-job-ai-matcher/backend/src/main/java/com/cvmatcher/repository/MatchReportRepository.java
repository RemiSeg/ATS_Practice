package com.cvmatcher.repository; 
import com.cvmatcher.model.MatchReport; 
import org.springframework.data.jpa.repository.JpaRepository; 
import java.util.*; 


public interface MatchReportRepository 
extends JpaRepository<MatchReport,Long> { 
    List<MatchReport> findByUserId(Long userId); 
}