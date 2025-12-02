package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Statistics;
import ru.hotel.lake.repository.StatisticsRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final StatisticsRepository repository;

    @Transactional(readOnly = true)
    public Page<Statistics> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Statistics> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Statistics save(Statistics statistics) {
        return repository.save(statistics);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

