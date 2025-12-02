package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.Guest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public interface GuestRepository extends JpaRepository<Guest, Integer> {
    @Query("SELECT g FROM Guest g ORDER BY g.lastName ASC, g.firstName ASC")
    List<Guest> findAllByOrderByLastNameAscFirstNameAsc();
    
    default List<Guest> findAllDistinctByOrderByLastNameAscFirstNameAsc() {
        List<Guest> all = findAllByOrderByLastNameAscFirstNameAsc();
        // Используем Map для удаления дубликатов по комбинации имени и фамилии
        // Но сохраняем все уникальные ID, чтобы не потерять гостей при редактировании
        Map<String, Guest> uniqueGuests = new LinkedHashMap<>();
        Map<Integer, Guest> guestsById = new LinkedHashMap<>();
        
        for (Guest guest : all) {
            if (guest != null && guest.getId() != null) {
                // Сохраняем по ID (приоритет - последний встреченный)
                guestsById.put(guest.getId(), guest);
                
                if (guest.getFirstName() != null && guest.getLastName() != null) {
                    String key = guest.getFirstName().toLowerCase().trim() + "|" + guest.getLastName().toLowerCase().trim();
                    uniqueGuests.putIfAbsent(key, guest);
                }
            }
        }
        
        // Если нужно найти конкретного гостя по ID, используем guestsById
        // Для отображения используем uniqueGuests (без дубликатов по имени)
        return uniqueGuests.values().stream()
                .sorted((g1, g2) -> {
                    int lastNameCompare = g1.getLastName().compareToIgnoreCase(g2.getLastName());
                    if (lastNameCompare != 0) return lastNameCompare;
                    return g1.getFirstName().compareToIgnoreCase(g2.getFirstName());
                })
                .collect(Collectors.toList());
    }
    
    // Метод для получения всех гостей без фильтрации дубликатов (для редактирования)
    default List<Guest> findAllForEditing() {
        // Для редактирования возвращаем всех гостей, но удаляем дубликаты по ID
        List<Guest> all = findAllByOrderByLastNameAscFirstNameAsc();
        Map<Integer, Guest> uniqueById = new LinkedHashMap<>();
        for (Guest guest : all) {
            if (guest != null && guest.getId() != null) {
                uniqueById.putIfAbsent(guest.getId(), guest);
            }
        }
        return uniqueById.values().stream()
                .sorted((g1, g2) -> {
                    int lastNameCompare = g1.getLastName().compareToIgnoreCase(g2.getLastName());
                    if (lastNameCompare != 0) return lastNameCompare;
                    return g1.getFirstName().compareToIgnoreCase(g2.getFirstName());
                })
                .collect(Collectors.toList());
    }
}
