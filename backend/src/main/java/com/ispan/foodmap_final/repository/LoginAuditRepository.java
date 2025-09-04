package com.ispan.foodmap_final.repository;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.LoginAudit;

public interface LoginAuditRepository extends JpaRepository<LoginAudit, Long> {

    Page<LoginAudit> findAllByOrderByAttemptTimeDesc(Pageable pageable);

    Page<LoginAudit> findByEmailContainingIgnoreCaseOrderByAttemptTimeDesc(
            String email, Pageable pageable);

    Page<LoginAudit> findByStatusCodeOrderByAttemptTimeDesc(
            Integer statusCode, Pageable pageable);

    Page<LoginAudit> findByEmailContainingIgnoreCaseAndStatusCodeOrderByAttemptTimeDesc(
            String email, Integer statusCode, Pageable pageable);
}
