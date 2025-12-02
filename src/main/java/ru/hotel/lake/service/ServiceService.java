package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.repository.ServiceRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServiceService {
    private final ServiceRepository repository;

    @Transactional(readOnly = true)
    public Page<ru.hotel.lake.entity.Service> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<ru.hotel.lake.entity.Service> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public ru.hotel.lake.entity.Service save(ru.hotel.lake.entity.Service service) {
        return repository.save(service);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

