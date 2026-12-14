package com.orange.voting;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final ContestantRepository contestants;
    private final PaymentRepository payments;
    private final VoteService service;
    private final ImageService images;

    public AdminApiController(ContestantRepository c, PaymentRepository p, VoteService s, ImageService i) {
        this.contestants = c;
        this.payments = p;
        this.service = s;
        this.images = i;
    }

    public record PendingView(Long id, String code, Long contestantId, int votes, int amount) {
        public static PendingView of(Payment p) {
            return new PendingView(p.getId(), p.getCode(), p.getContestantId(), p.getVotes(), p.getAmount());
        }
    }

    @GetMapping("/pending")
    public List<PendingView> pending() {
        return service.pendingClaims().stream().map(PendingView::of).toList();
    }

    @GetMapping("/contestants")
    public List<PublicApiController.ContestantView> all() {
        return service.allSlots().stream().map(PublicApiController.ContestantView::of).toList();
    }

    @PostMapping("/verify")
    public Map<String, Object> verify(@RequestBody Map<String, String> body) {
        return service.verify(body.get("code"));
    }

    @PostMapping("/reject")
    public Map<String, Object> reject(@RequestBody Map<String, String> body) {
        return service.reject(body.get("code"));
    }

    @PostMapping("/reset")
    @Transactional
    public ResponseEntity<?> resetAll() {
        payments.deleteAll();
        List<Contestant> all = contestants.findAll();
        for (Contestant c : all) {
            c.setName(null);
            c.setCategory(null);
            c.setPhotoUrl(null);
            c.setVotes(0L);
        }
        contestants.saveAll(all);
        return ResponseEntity.ok(Map.of("ok", true, "msg", "All test data cleared successfully"));
    }

    @PostMapping("/contestant")
    public ResponseEntity<?> saveContestant(
            @RequestParam int slot,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) MultipartFile photo) {
        try {
            Contestant c = contestants.findBySlot(slot).orElseGet(() -> {
                Contestant n = new Contestant();
                n.setSlot(slot);
                return n;
            });

            if (name != null) c.setName(name.isBlank() ? null : name.trim());
            if (category != null && !category.isBlank()) c.setCategory(category);

            if (photo != null && !photo.isEmpty()) {
                String url = images.processAndUpload(photo, "mr-miss-nyanza");
                c.setPhotoUrl(url);
            }

            contestants.save(c);
            return ResponseEntity.ok(Map.of("ok", true, "msg", "Saved successfully"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("ok", false, "msg", e.getMessage()));
        }
    }
}
