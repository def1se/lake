package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.Booking;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.guest LEFT JOIN FETCH b.organization LEFT JOIN FETCH b.hotel ORDER BY b.id DESC")
    List<Booking> findAllWithAssociations();
    
    @Query("SELECT b FROM Booking b LEFT JOIN FETCH b.guest LEFT JOIN FETCH b.organization LEFT JOIN FETCH b.hotel WHERE b.id = :id")
    java.util.Optional<Booking> findByIdWithAssociations(Integer id);
}
