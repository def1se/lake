package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.HotelBuilding;
import ru.hotel.lake.repository.HotelBuildingRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HotelBuildingService {
    private final HotelBuildingRepository repository;

    @Transactional(readOnly = true)
    public Page<HotelBuilding> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<HotelBuilding> findById(Integer id) {
        return repository.findById(id);
    }

    @Transactional
    public HotelBuilding save(HotelBuilding hotel) {
        return repository.save(hotel);
    }

    @Transactional
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}

