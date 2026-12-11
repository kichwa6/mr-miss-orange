package com.orange.voting;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;

    @Column(nullable = false, unique = true) 
    private String code;
    
    @Column(name = "contestant_id", nullable = false) 
    private Long contestantId;
    
    @Column(nullable = false) 
    private int votes;
    
    @Column(nullable = false) 
    private int amount;
    
    @Column(nullable = false) 
    private String status = "pending";
    
    @Column(name = "created_at", nullable = false) 
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Long getContestantId() { return contestantId; }
    public void setContestantId(Long id) { this.contestantId = id; }
    public int getVotes() { return votes; }
    public void setVotes(int votes) { this.votes = votes; }
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
