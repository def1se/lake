package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.CheckIn;

@Repository
public interface CheckInRepository extends JpaRepository<CheckIn, Integer> {
}

