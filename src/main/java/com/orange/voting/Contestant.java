package com.orange.voting;

import jakarta.persistence.*;

@Entity
@Table(name = "contestants")
public class Contestant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true) 
    private int slot;
    
    private String name;
    private String category;
    
    @Column(name = "photo_url") 
    private String photoUrl;
    
    @Column(nullable = false) 
    private long votes = 0L;
    
    public Long getId() { return id; }
    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public long getVotes() { return votes; }
    public void setVotes(long votes) { this.votes = votes; }
}