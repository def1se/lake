package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.Room;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {
    @Query("SELECT r FROM Room r JOIN FETCH r.hotel JOIN FETCH r.roomType ORDER BY r.hotel.name, r.number")
    List<Room> findAllWithAssociations();
}

