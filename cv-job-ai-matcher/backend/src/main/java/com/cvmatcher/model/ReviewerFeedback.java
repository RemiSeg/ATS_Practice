package com.cvmatcher.model;
import com.cvmatcher.enums.ReviewerDecision;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity 
@Table(name="reviewer_feedback") 
public class ReviewerFeedback{
    
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY) 
    private Long id; 
    
    @ManyToOne 
    @JoinColumn(name="match_report_id") 
    private MatchReport matchReport; 
    
    @ManyToOne 
    @JoinColumn(name="reviewer_id") 
    private User reviewer; 
    private Integer reviewerScore; 
    private String reviewerNotes; 
    
    @Enumerated(EnumType.STRING) 
    private ReviewerDecision decision; 
    
    @Column(name="created_at",nullable=false,updatable=false) 
    private LocalDateTime createdAt; 
    
    @PrePersist 
    void p(){
        createdAt=LocalDateTime.now();
    } 
    
    public Long getId(){return id;} 
    public MatchReport getMatchReport(){return matchReport;} 
    public void setMatchReport(MatchReport m){matchReport=m;} 
    public User getReviewer(){return reviewer;} 
    public void setReviewer(User r){reviewer=r;} 
    public Integer getReviewerScore(){return reviewerScore;} 
    public void setReviewerScore(Integer r){reviewerScore=r;} 
    public String getReviewerNotes(){return reviewerNotes;} 
    public void setReviewerNotes(String r){reviewerNotes=r;} 
    public ReviewerDecision getDecision(){return decision;} 
    public void setDecision(ReviewerDecision d){decision=d;} 
    public LocalDateTime getCreatedAt(){return createdAt;}

}