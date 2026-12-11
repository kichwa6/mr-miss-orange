package com.orange.voting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class VoteService {
    public record Tier(int votes, int amount) {}
    public static final List<Tier> TIERS = List.of(
        new Tier(1, 10), new Tier(2, 20), new Tier(5, 50), new Tier(7, 70), new Tier(10, 100)
    );
    
    private final ContestantRepository contestants;
    private final PaymentRepository payments;
    
    public VoteService(ContestantRepository c, PaymentRepository p) { 
        this.contestants = c; 
        this.payments = p; 
    }
    
    public List<Contestant> allSlots() { return contestants.findAllByOrderBySlotAsc(); }
    public List<Contestant> leaderboard() { return contestants.findAllByOrderByVotesDesc(); }
    public List<Payment> pendingClaims() { return payments.findByStatusOrderByCreatedAtAsc("pending"); }
    public Contestant requireContestant(Long id) { return contestants.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found")); }

    public Map<String, Object> claim(String rawCode, Long contestantId, int tierIndex) {
        if (rawCode == null || rawCode.trim().length() < 8) return Map.of("ok", false, "msg", "Enter full SMS code");
        if (tierIndex < 0 || tierIndex >= TIERS.size()) return Map.of("ok", false, "msg", "Invalid tier");
        
        Contestant c; 
        try { c = requireContestant(contestantId); } 
        catch (Exception e) { return Map.of("ok", false, "msg", "Contestant missing"); }
        
        String code = rawCode.trim().toUpperCase();
        if (payments.findByCodeIgnoreCase(code).isPresent()) return Map.of("ok", false, "msg", "Code already submitted");
        
        Tier tier = TIERS.get(tierIndex);
        Payment p = new Payment(); 
        p.setCode(code); 
        p.setContestantId(c.getId()); 
        p.setVotes(tier.votes()); 
        p.setAmount(tier.amount());
        payments.save(p);
        
        return Map.of("ok", true, "msg", "Vote received — pending review");
    }

    @Transactional
    public Map<String, Object> verify(String code) {
        if (code == null || code.isBlank()) return Map.of("ok", false, "msg", "Missing code");
        Optional<Payment> found = payments.findByCodeIgnoreCase(code.trim());
        if (found.isEmpty()) return Map.of("ok", false, "msg", "Code not found");
        
        Payment p = found.get();
        if (!"pending".equals(p.getStatus())) return Map.of("ok", false, "msg", "Already " + p.getStatus());
        
        Contestant c = contestants.findById(p.getContestantId()).orElse(null);
        if (c == null) return Map.of("ok", false, "msg", "Contestant missing");
        
        p.setStatus("verified"); 
        c.setVotes(c.getVotes() + p.getVotes());
        payments.save(p); 
        contestants.save(c);
        
        return Map.of("ok", true, "msg", "Credited " + p.getVotes() + " votes");
    }

    @Transactional
    public Map<String, Object> reject(String code) {
        if (code == null || code.isBlank()) return Map.of("ok", false, "msg", "Missing code");
        Optional<Payment> found = payments.findByCodeIgnoreCase(code.trim());
        if (found.isEmpty()) return Map.of("ok", false, "msg", "Code not found");
        
        Payment p = found.get();
        if (!"pending".equals(p.getStatus())) return Map.of("ok", false, "msg", "Already " + p.getStatus());
        
        p.setStatus("rejected"); 
        payments.save(p);
        return Map.of("ok", true, "msg", "Rejected");
    }
}