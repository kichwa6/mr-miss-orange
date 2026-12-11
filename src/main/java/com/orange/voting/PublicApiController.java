package com.orange.voting;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicApiController {
    public record ContestantView(Long id, int slot, String name, String category, String photoUrl, long votes) {
        public static ContestantView of(Contestant c) { return new ContestantView(c.getId(), c.getSlot(), c.getName(), c.getCategory(), c.getPhotoUrl(), c.getVotes()); }
    }
    public record ClaimRequest(String code, Long contestantId, int tier) {}
    
    private final VoteService service;
    @Value("${app.close-at}") private String closeAt;
    @Value("${app.pay.method}") private String payMethod;
    @Value("${app.pay.number}") private String payNumber;
    @Value("${app.pay.name}") private String payName;
    @Value("${app.pay.account}") private String payAccount;

    public PublicApiController(VoteService s) { this.service = s; }

    @GetMapping("/config")
    public Map<String, Object> config() {
        return Map.of("closeAt", closeAt, "tiers", VoteService.TIERS, 
            "pay", Map.of("method", payMethod, "number", payNumber, "name", payName, "account", payAccount));
    }
    
    @GetMapping("/contestants")
    public List<ContestantView> contestants() { return service.leaderboard().stream().map(ContestantView::of).toList(); }
    
    @PostMapping("/claim")
    public Map<String, Object> claim(@RequestBody ClaimRequest r) { return service.claim(r.code(), r.contestantId(), r.tier()); }
}