package com.cvmatcher.exception; 

public class AiReviewException extends RuntimeException { 
    public AiReviewException(String m){
        super(m);
    } 
    
    public AiReviewException(String m, Throwable t){
        super(m,t);
    } 
}
