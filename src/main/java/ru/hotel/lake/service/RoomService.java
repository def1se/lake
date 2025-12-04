package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Room;
import ru.hotel.lake.repository.RoomRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository repository;

    @Transactional(readOnly = true)
    public Page<Room> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Room> findById(Integer id) {
        return repository.findByIdWithAssociations(id);
    }

    @Transactional
    public Room save(Room room) {
        return repository.save(room);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

