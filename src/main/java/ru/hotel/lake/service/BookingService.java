package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.Booking;
import ru.hotel.lake.repository.BookingRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public List<Booking> findAll() {
        return bookingRepository.findAllWithAssociations();
    }

    @Transactional(readOnly = true)
    public Page<Booking> findAll(Pageable pageable) {
        return bookingRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Booking> findById(Integer id) {
        return bookingRepository.findByIdWithAssociations(id);
    }

    @Transactional
    public Booking save(Booking booking) {
        return bookingRepository.save(booking);
    }

    @Transactional
    public void deleteById(Integer id) {
        bookingRepository.deleteById(id);
    }
}
