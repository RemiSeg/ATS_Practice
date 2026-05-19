package com.cvmatcher.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity 
@Table(name="job_descriptions") 
public class JobDescription{
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY) 
    private Long id; 
    
    @ManyToOne(optional=false) 
    @JoinColumn(name="created_by_user_id") 
    private User createdBy;
    private String title; 
    private String company; 
    
    @Column(name="description_text",nullable=false,columnDefinition="TEXT") 
    private String descriptionText; 
    
    @Column(name="created_at",nullable=false,updatable=false) 
    private LocalDateTime createdAt; 
    
    @PrePersist 
    void p(){
        createdAt=LocalDateTime.now();
    } 
    
    
    public Long getId(){return id;} 
    public User getCreatedBy(){return createdBy;} 
    public void setCreatedBy(User u){createdBy=u;} 
    public String getTitle(){return title;} 
    public void setTitle(String t){title=t;} 
    public String getCompany(){return company;} 
    public void setCompany(String c){company=c;} 
    public String getDescriptionText(){return descriptionText;} 
    public void setDescriptionText(String d){descriptionText=d;} 
    public LocalDateTime getCreatedAt(){return createdAt;}
}