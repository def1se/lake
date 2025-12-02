package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Contract;
import ru.hotel.lake.repository.ContractRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContractService {
    private final ContractRepository repository;

    @Transactional(readOnly = true)
    public Page<Contract> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Contract> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Contract save(Contract contract) {
        return repository.save(contract);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

