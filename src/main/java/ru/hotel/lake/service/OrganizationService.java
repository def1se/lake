package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Organization;
import ru.hotel.lake.repository.OrganizationRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationRepository repository;

    @Transactional(readOnly = true)
    public Page<Organization> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Organization> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Organization save(Organization organization) {
        return repository.save(organization);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

