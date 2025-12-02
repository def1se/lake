package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Debt;
import ru.hotel.lake.repository.DebtRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DebtService {
    private final DebtRepository repository;

    @Transactional(readOnly = true)
    public Page<Debt> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Debt> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Debt save(Debt debt) {
        return repository.save(debt);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

