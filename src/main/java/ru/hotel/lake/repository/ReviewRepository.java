package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
}

