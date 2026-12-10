package com.example.smartqueueapi.repository;

import com.example.smartqueueapi.enums.QueueStatus;
import com.example.smartqueueapi.model.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findAllByStatusOrderByCreatedAtAscIdAsc(QueueStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Customer> findFirstByStatusOrderByCreatedAtAscIdAsc(QueueStatus status);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.status = :status AND " +
            "(c.createdAt < :createdAt OR (c.createdAt = :createdAt AND c.id < :id))")
    long countAheadInQueue(@Param("status") QueueStatus status, @Param("createdAt")
    LocalDateTime createdAt, @Param("id") Long id);
}
