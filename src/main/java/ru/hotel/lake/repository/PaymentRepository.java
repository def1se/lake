package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {
}

