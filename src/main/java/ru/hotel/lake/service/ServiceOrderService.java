package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.ServiceOrder;
import ru.hotel.lake.repository.ServiceOrderRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ServiceOrderService {
    private final ServiceOrderRepository repository;

    @Transactional(readOnly = true)
    public Page<ServiceOrder> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<ServiceOrder> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public ServiceOrder save(ServiceOrder serviceOrder) {
        return repository.save(serviceOrder);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

