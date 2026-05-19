package com.cvmatcher.model;
import com.cvmatcher.enums.MatchStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity 
@Table(name="match_reports") 
public class MatchReport{
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY) 
    private Long id; 
    
    @ManyToOne 
    @JoinColumn(name="user_id") 
    private User user; 
    
    @ManyToOne 
    @JoinColumn(name="cv_document_id") 
    private CvDocument cvDocument; 
    
    @ManyToOne 
    @JoinColumn(name="job_description_id") 
    private JobDescription jobDescription; 
    private Integer overallScore; 
    
    @Column(columnDefinition="jsonb") 
    private String matchedSkills; 
    
    @Column(columnDefinition="jsonb") 
    private String missingSkills; 
    
    @Column(columnDefinition="jsonb") 
    private String strengths; 
    
    @Column(columnDefinition="jsonb") 
    private String weaknesses; 
    private String experienceMatch; 
    private String educationMatch; 
    private String recommendation; 
    
    @Column(columnDefinition="TEXT") 
    private String aiExplanation; 
    
    @Enumerated(EnumType.STRING) 
    private MatchStatus status; 
    
    @Column(name="created_at",nullable=false,updatable=false) 
    private LocalDateTime createdAt; 
    
    @PrePersist 
    void p(){
        createdAt=LocalDateTime.now();
    } 
    
    
    public Long getId(){return id;} 
    public User getUser(){return user;} 
    public void setUser(User u){user=u;} 
    public CvDocument getCvDocument(){return cvDocument;} 
    public void setCvDocument(CvDocument c){cvDocument=c;} 
    public JobDescription getJobDescription(){return jobDescription;} 
    public void setJobDescription(JobDescription j){jobDescription=j;} 
    public Integer getOverallScore(){return overallScore;} 
    public void setOverallScore(Integer o){overallScore=o;} 
    public String getMatchedSkills(){return matchedSkills;} 
    public void setMatchedSkills(String s){matchedSkills=s;} 
    public String getMissingSkills(){return missingSkills;} 
    public void setMissingSkills(String s){missingSkills=s;} 
    public String getStrengths(){return strengths;} 
    public void setStrengths(String s){strengths=s;} 
    public String getWeaknesses(){return weaknesses;} 
    public void setWeaknesses(String s){weaknesses=s;} 
    public String getExperienceMatch(){return experienceMatch;} 
    public void setExperienceMatch(String s){experienceMatch=s;} 
    public String getEducationMatch(){return educationMatch;} 
    public void setEducationMatch(String s){educationMatch=s;} 
    public String getRecommendation(){return recommendation;} 
    public void setRecommendation(String s){recommendation=s;} 
    public String getAiExplanation(){return aiExplanation;} 
    public void setAiExplanation(String s){aiExplanation=s;} 
    public MatchStatus getStatus(){return status;} 
    public void setStatus(MatchStatus s){status=s;} 
    public LocalDateTime getCreatedAt(){return createdAt;}

}