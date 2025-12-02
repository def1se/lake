package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.Debt;

@Repository
public interface DebtRepository extends JpaRepository<Debt, Integer> {
}

