package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Guest;
import ru.hotel.lake.repository.GuestRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GuestService {
    private final GuestRepository repository;

    @Transactional(readOnly = true)
    public Page<Guest> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Guest> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public Guest save(Guest guest) {
        return repository.save(guest);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

