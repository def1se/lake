package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.RoomType;
import ru.hotel.lake.repository.RoomTypeRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoomTypeService {
    private final RoomTypeRepository repository;

    @Transactional(readOnly = true)
    public Page<RoomType> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<RoomType> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public RoomType save(RoomType roomType) {
        return repository.save(roomType);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

