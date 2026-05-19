package com.cvmatcher.repository; 
import com.cvmatcher.model.CvDocument; 
import org.springframework.data.jpa.repository.JpaRepository; 
import java.util.*; 

public interface CvDocumentRepository extends JpaRepository<CvDocument,Long> { 
    List<CvDocument> findByUserId(Long userId); 
}