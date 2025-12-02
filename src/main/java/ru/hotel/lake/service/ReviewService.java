package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Review;
import ru.hotel.lake.repository.ReviewRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository repository;

    @Transactional(readOnly = true)
    public Page<Review> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Review> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Review save(Review review) {
        return repository.save(review);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

