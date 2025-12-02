package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.CheckIn;
import ru.hotel.lake.repository.CheckInRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CheckInService {
    private final CheckInRepository repository;

    @Transactional(readOnly = true)
    public Page<CheckIn> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<CheckIn> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public CheckIn save(CheckIn checkIn) {
        return repository.save(checkIn);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

