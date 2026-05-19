package com.cvmatcher.repository; 
import com.cvmatcher.model.JobDescription; 
import org.springframework.data.jpa.repository.JpaRepository; 
import java.util.*; 


public interface JobDescriptionRepository extends JpaRepository<JobDescription,Long> { 
    List<JobDescription> findByCreatedById(Long userId); 
}