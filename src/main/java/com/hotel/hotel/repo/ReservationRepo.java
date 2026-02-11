package com.hotel.hotel.repo;


import com.hotel.hotel.model.Reservation;
import com.hotel.hotel.model.Room;
import com.hotel.hotel.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepo extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUser(User user);
    List<Reservation> findByRoom(Room room);
}