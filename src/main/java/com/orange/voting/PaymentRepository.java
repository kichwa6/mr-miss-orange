package com.orange.voting;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByCodeIgnoreCase(String code);
    List<Payment> findByStatusOrderByCreatedAtAsc(String status);
}