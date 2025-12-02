package ru.hotel.lake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.hotel.lake.entity.ReportEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<ReportEntity, Long> {

    // 1. Фирмы по объему
    @Query(value = """
        SELECT o.name, COUNT(br.id) AS rooms_booked
        FROM organizations o
        JOIN bookings b ON b.organization_id = o.id
        JOIN booking_rooms br ON br.booking_id = b.id
        WHERE b.is_cancelled = false
          AND b.check_in >= COALESCE(:dateFrom, '1900-01-01'::date)
          AND b.check_out <= COALESCE(:dateTo, '2099-12-31'::date)
        GROUP BY o.id, o.name
        HAVING COUNT(br.id) >= :minRooms
        ORDER BY rooms_booked DESC
        """, nativeQuery = true)
    List<Object[]> findOrganizationsByVolume(
            @Param("minRooms") Integer minRooms,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo
    );

    // 2. Постояльцы по характеристикам
    @Query(value = """
        SELECT DISTINCT
            g.first_name, g.last_name, g.phone,
            hb.name, rt.name, b.check_in, b.check_out
        FROM guests g
        JOIN bookings b ON b.guest_id = g.id
        JOIN booking_rooms br ON br.booking_id = b.id
        JOIN rooms r ON br.room_id = r.id
        JOIN hotel_buildings hb ON r.hotel_id = hb.id
        JOIN room_types rt ON r.room_type_id = rt.id
        WHERE b.is_cancelled = false
          AND b.check_in >= :dateFrom AND b.check_out <= :dateTo
          AND (:hotelId = -1 OR r.hotel_id = :hotelId)
          AND (:roomTypeId = -1 OR r.room_type_id = :roomTypeId)
          AND (:minCapacity = 0 OR rt.capacity >= :minCapacity)
        ORDER BY g.last_name, b.check_in
        """, nativeQuery = true)
    List<Object[]> findGuestsByRoomCharacteristics(
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            @Param("hotelId") Integer hotelId,
            @Param("roomTypeId") Integer roomTypeId,
            @Param("minCapacity") Integer minCapacity
    );

    // 3. Свободные номера сейчас
    @Query(value = """
        SELECT r.id, r.number, hb.name, rt.name, rt.capacity
        FROM rooms r
        JOIN hotel_buildings hb ON r.hotel_id = hb.id
        JOIN room_types rt ON r.room_type_id = rt.id
        WHERE NOT EXISTS (
            SELECT 1 FROM booking_rooms br
            JOIN bookings b ON br.booking_id = b.id
            WHERE br.room_id = r.id
              AND b.is_cancelled = false
              AND (b.status IS NULL OR b.status IN ('confirmed', 'checked_in'))
              AND b.check_in <= CURRENT_DATE
              AND b.check_out > CURRENT_DATE
        )
        ORDER BY hb.name, r.number
        """, nativeQuery = true)
    List<Object[]> findFreeRoomsNow();

    // 4. Свободные номера на дату
    @Query(value = """
        SELECT r.id, r.number, hb.name, rt.name, rt.capacity
        FROM rooms r
        JOIN hotel_buildings hb ON r.hotel_id = hb.id
        JOIN room_types rt ON r.room_type_id = rt.id
        WHERE (:hotelId = -1 OR r.hotel_id = :hotelId)
          AND (:roomTypeId = -1 OR r.room_type_id = :roomTypeId)
          AND (:minCapacity = 0 OR rt.capacity >= :minCapacity)
          AND NOT EXISTS (
            SELECT 1 FROM booking_rooms br
            JOIN bookings b ON br.booking_id = b.id
            WHERE br.room_id = r.id
              AND b.is_cancelled = false
              AND (b.status IS NULL OR b.status IN ('confirmed', 'checked_in'))
              AND b.check_in <= :onDate
              AND b.check_out > :onDate
          )
        ORDER BY hb.name, r.number
        """, nativeQuery = true)
    List<Object[]> findFreeRoomsOnDate(
            @Param("onDate") LocalDate onDate,
            @Param("hotelId") Integer hotelId,
            @Param("roomTypeId") Integer roomTypeId,
            @Param("minCapacity") Integer minCapacity
    );

    // 5. Окно простоя номера
    @Query(value = """
        SELECT r.number, hb.name, rt.name,
               CAST(:fromDate AS DATE) AS free_from,
               COALESCE((
                   SELECT MIN(b.check_in)
                   FROM booking_rooms br
                   JOIN bookings b ON br.booking_id = b.id
                   WHERE br.room_id = :roomId
                     AND b.is_cancelled = false
                     AND b.check_in >= CAST(:fromDate AS DATE)
               ), CAST('2099-12-31' AS DATE)) AS free_to
        FROM rooms r
        JOIN hotel_buildings hb ON r.hotel_id = hb.id
        JOIN room_types rt ON r.room_type_id = rt.id
        WHERE r.id = :roomId
        """, nativeQuery = true)
    List<Object[]> findRoomVacancy(
            @Param("roomId") Integer roomId,
            @Param("fromDate") LocalDate fromDate
    );

    // 6. Освобождающиеся к дате
    @Query(value = """
        SELECT r.number, hb.name, rt.name, b.check_out,
               g.first_name || ' ' || g.last_name
        FROM booking_rooms br
        JOIN bookings b ON br.booking_id = b.id
        JOIN rooms r ON br.room_id = r.id
        JOIN hotel_buildings hb ON r.hotel_id = hb.id
        JOIN room_types rt ON r.room_type_id = rt.id
        JOIN guests g ON b.guest_id = g.id
        WHERE b.is_cancelled = false
          AND (b.status IS NULL OR b.status IN ('confirmed', 'checked_in'))
          AND b.check_out <= :freeByDate
          AND b.check_in < :freeByDate
        ORDER BY b.check_out, r.number
        """, nativeQuery = true)
    List<Object[]> findOccupiedRoomsFreeByDate(@Param("freeByDate") LocalDate freeByDate);

    // 7. Предпочтения фирмы
    @Query(value = """
        SELECT rt.name, rt.capacity, COUNT(br.id), COALESCE(SUM(br.price * (b.check_out - b.check_in)), 0)
        FROM booking_rooms br
        JOIN bookings b ON br.booking_id = b.id
        JOIN rooms r ON br.room_id = r.id
        JOIN room_types rt ON r.room_type_id = rt.id
        WHERE b.organization_id = :orgId
          AND b.is_cancelled = false
          AND b.check_in >= :dateFrom AND b.check_out <= :dateTo
        GROUP BY rt.id, rt.name, rt.capacity
        ORDER BY COUNT(br.id) DESC
        """, nativeQuery = true)
    List<Object[]> findOrgPreferredRooms(
            @Param("orgId") Integer orgId,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo
    );

    // 8. Недовольные
    @Query(value = """
        SELECT g.first_name || ' ' || g.last_name, rv.rating, rv.comment, b.check_out
        FROM reviews rv
        JOIN bookings b ON rv.booking_id = b.id
        JOIN guests g ON b.guest_id = g.id
        WHERE rv.rating <= :maxRating
        ORDER BY rv.rating, b.check_out DESC
        """, nativeQuery = true)
    List<Object[]> findDissatisfied(@Param("maxRating") Integer maxRating);

    // 9. Рентабельность
    @Query(value = """
        SELECT rt.name, rt.capacity,
               COUNT(br.id),
               COALESCE(SUM(br.price * (b.check_out - b.check_in)), 0),
               COALESCE(SUM(br.price * (b.check_out - b.check_in)), 0) * (100 - :overhead) / 100
        FROM room_types rt
        LEFT JOIN rooms r ON r.room_type_id = rt.id
        LEFT JOIN booking_rooms br ON br.room_id = r.id
        LEFT JOIN bookings b ON br.booking_id = b.id AND b.is_cancelled = false
        WHERE (COALESCE(:dateFrom, '1900-01-01'::date) = '1900-01-01'::date OR b.check_in >= :dateFrom)
          AND (COALESCE(:dateTo, '2099-12-31'::date) = '2099-12-31'::date OR b.check_out <= :dateTo)
          AND (:roomTypeId = -1 OR rt.id = :roomTypeId)
          AND (:minCapacity = 0 OR rt.capacity >= :minCapacity)
        GROUP BY rt.id
        HAVING COALESCE(SUM(br.price * (b.check_out - b.check_in)), 0) > 0
        ORDER BY 5 DESC
        """, nativeQuery = true)
    List<Object[]> findProfitability(
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            @Param("roomTypeId") Integer roomTypeId,
            @Param("minCapacity") Integer minCapacity,
            @Param("overhead") BigDecimal overhead
    );

    // 10. Гость в номере
    @Query(value = """
        SELECT g.first_name || ' ' || g.last_name, g.phone,
               COALESCE(SUM(so.price), 0),
               COALESCE(STRING_AGG(DISTINCT s.name, ', '), ''),
               COALESCE(STRING_AGG(DISTINCT rv.comment, ' | '), '')
        FROM booking_rooms br
        JOIN bookings b ON br.booking_id = b.id
        JOIN guests g ON b.guest_id = g.id
        LEFT JOIN service_orders so ON so.booking_id = b.id
        LEFT JOIN services s ON so.service_id = s.id
        LEFT JOIN reviews rv ON rv.booking_id = b.id
        WHERE br.room_id = :roomId
          AND b.is_cancelled = false
          AND (b.status IS NULL OR b.status IN ('confirmed', 'checked_in'))
          AND b.check_in <= CAST(:onDate AS DATE) 
          AND b.check_out > CAST(:onDate AS DATE)
        GROUP BY g.id, g.first_name, g.last_name, g.phone
        """, nativeQuery = true)
    List<Object[]> findGuestInRoom(@Param("roomId") Integer roomId, @Param("onDate") LocalDate onDate);

    // 11. Договоры
    @Query(value = """
        SELECT o.name, o.type, c.start_date, c.end_date, c.discount_percent
        FROM contracts c
        JOIN organizations o ON c.organization_id = o.id
        WHERE c.start_date <= CAST(:dateTo AS DATE) 
          AND c.end_date >= CAST(:dateFrom AS DATE)
        ORDER BY c.start_date
        """, nativeQuery = true)
    List<Object[]> findContracts(@Param("dateFrom") LocalDate dateFrom, @Param("dateTo") LocalDate dateTo);

    // 12. Часто посещающие
    @Query(value = """
        SELECT g.first_name || ' ' || g.last_name, COUNT(b.id), COALESCE(SUM(b.total_price), 0)
        FROM guests g
        JOIN bookings b ON b.guest_id = g.id
        WHERE b.is_cancelled = false
          AND (:hotelId = -1 OR b.hotel_id = :hotelId)
        GROUP BY g.id
        ORDER BY COUNT(b.id) DESC
        LIMIT :top
        """, nativeQuery = true)
    List<Object[]> findFrequentGuests(@Param("hotelId") Integer hotelId, @Param("top") Integer top);

    // 13. Новые клиенты
    @Query(value = """
        SELECT g.first_name || ' ' || g.last_name, g.phone, MIN(b.check_in)
        FROM guests g
        JOIN bookings b ON b.guest_id = g.id
        WHERE b.is_cancelled = false
          AND b.check_in >= :dateFrom
          AND b.check_in <= :dateTo
          AND NOT EXISTS (
            SELECT 1 FROM bookings b2
            WHERE b2.guest_id = g.id AND b2.check_in < :dateFrom
          )
        GROUP BY g.id
        ORDER BY MIN(b.check_in)
        """, nativeQuery = true)
    List<Object[]> findNewClients(@Param("dateFrom") LocalDate dateFrom, @Param("dateTo") LocalDate dateTo);

    // 14. История клиента
    @Query(value = """
        SELECT hb.name, 
               CASE 
                   WHEN COUNT(r.id) > 0 THEN STRING_AGG(DISTINCT r.number, ', ')
                   ELSE 'Номера не назначены'
               END AS room_numbers,
               b.check_in, b.check_out,
               COALESCE(SUM(br.price * (b.check_out - b.check_in)), 0),
               COALESCE(SUM(so.price), 0),
               COALESCE(SUM(p.amount), 0)
        FROM guests g
        JOIN bookings b ON b.guest_id = g.id
        JOIN hotel_buildings hb ON b.hotel_id = hb.id
        LEFT JOIN booking_rooms br ON br.booking_id = b.id
        LEFT JOIN rooms r ON br.room_id = r.id
        LEFT JOIN service_orders so ON so.booking_id = b.id
        LEFT JOIN payments p ON p.booking_id = b.id
        WHERE g.first_name = :firstName AND g.last_name = :lastName
          AND b.is_cancelled = false
        GROUP BY b.id, hb.name, b.check_in, b.check_out
        ORDER BY b.check_in
        """, nativeQuery = true)
    List<Object[]> findPersonHistory(@Param("firstName") String firstName, @Param("lastName") String lastName);

    // 15. Кто занимал номер
    @Query(value = """
        SELECT g.first_name || ' ' || g.last_name, b.check_in, b.check_out
        FROM booking_rooms br
        JOIN bookings b ON br.booking_id = b.id
        JOIN guests g ON b.guest_id = g.id
        WHERE br.room_id = :roomId
          AND b.is_cancelled = false
          AND b.check_in <= CAST(:dateTo AS DATE)
          AND b.check_out >= CAST(:dateFrom AS DATE)
        GROUP BY g.first_name, g.last_name, b.check_in, b.check_out
        ORDER BY b.check_in, g.last_name, g.first_name
        """, nativeQuery = true)
    List<Object[]> findRoomOccupants(
            @Param("roomId") Integer roomId,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo
    );

    // 16. Доля партнёров
    @Query(value = """
        SELECT 
            COALESCE(partner_cnt, 0) AS partner_count,
            COALESCE(total_cnt, 0) AS total_count,
            ROUND(COALESCE(partner_cnt * 100.0 / NULLIF(total_cnt, 0), 0), 2) AS percentage
        FROM (
            SELECT 
                (SELECT COUNT(b.id) FROM bookings b WHERE b.organization_id IS NOT NULL) AS partner_cnt,
                (SELECT COUNT(b.id) FROM bookings b) AS total_cnt
        ) AS stats
        """, nativeQuery = true)
    List<Object[]> findPartnersShare();
}

