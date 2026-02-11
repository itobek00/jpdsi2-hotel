package com.hotel.hotel.repo;

import com.hotel.hotel.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepo extends JpaRepository<Room, Long> {}