package com.orange.voting;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContestantRepository extends JpaRepository<Contestant, Long> {
    Optional<Contestant> findBySlot(int slot);
    List<Contestant> findAllByOrderBySlotAsc();
    List<Contestant> findAllByOrderByVotesDesc();
}