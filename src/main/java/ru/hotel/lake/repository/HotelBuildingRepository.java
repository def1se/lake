package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.HotelBuilding;

import java.util.List;

@Repository
public interface HotelBuildingRepository extends JpaRepository<HotelBuilding, Integer> {
    List<HotelBuilding> findAllByOrderByName();
}

