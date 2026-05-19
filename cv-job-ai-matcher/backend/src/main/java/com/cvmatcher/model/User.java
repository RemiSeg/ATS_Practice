package com.cvmatcher.model;
import com.cvmatcher.enums.UserRole;
import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity 
@Table(name="users") 
public class User { 
    
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY) 
    private Long id; 
    
    @Column(unique=true,nullable=false,length=100) 
    private String username; 
    
    @Column(name="password_hash",nullable=false) 
    private String passwordHash; 
    
    @Enumerated(EnumType.STRING) 
    @Column(nullable=false) 
    private UserRole role; 


    @Column(name="created_at",nullable=false,updatable=false) 
    private LocalDateTime createdAt; 
    
    @PrePersist 
    void pre(){
        createdAt=LocalDateTime.now();
    }

    
    public Long getId(){return id;} 
    public void setId(Long id){this.id=id;} 
    public String getUsername(){return username;} 
    public void setUsername(String u){username=u;} 
    public String getPasswordHash(){return passwordHash;} 
    public void setPasswordHash(String p){passwordHash=p;} 
    public UserRole getRole(){return role;} 
    public void setRole(UserRole r){role=r;} 
    public LocalDateTime getCreatedAt(){return createdAt;} 

}
