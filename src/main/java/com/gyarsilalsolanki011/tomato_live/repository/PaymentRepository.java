package com.gyarsilalsolanki011.tomato_live.repository;

import com.gyarsilalsolanki011.tomato_live.model.entity.Payment;
import com.gyarsilalsolanki011.tomato_live.model.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrder_Id(Long orderId);

    Optional<Payment> findByTransactionId(String transactionId);

    boolean existsByOrder_Id(Long orderId);

    List<Payment> findByStatus(PaymentStatus status);

}
