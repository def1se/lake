package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.Service;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Integer> {
}

