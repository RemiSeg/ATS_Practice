package com.cvmatcher.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity 
@Table(name="cv_documents") 
public class CvDocument{
    
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY) 
    private Long id; 
    
    @ManyToOne(optional=false) 
    @JoinColumn(name="user_id") 
    private User user; 
    
    @Column(name="file_name",nullable=false) 
    private String fileName; 
    
    @Column(name="extracted_text",nullable=false,columnDefinition="TEXT") 
    private String extractedText; 
    
    @Column(name="created_at",nullable=false,updatable=false) 
    private LocalDateTime createdAt; 
    
    @PrePersist 
    void p(){
        createdAt=LocalDateTime.now();
    } 
    
    
    public Long getId(){return id;} 
    public User getUser(){return user;} 
    public void setUser(User u){user=u;} 
    public String getFileName(){return fileName;} 
    public void setFileName(String f){fileName=f;} 
    public String getExtractedText(){return extractedText;} 
    public void setExtractedText(String t){extractedText=t;} 
    public LocalDateTime getCreatedAt(){return createdAt;}
}