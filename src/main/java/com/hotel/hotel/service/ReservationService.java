package com.hotel.hotel.service;

import com.hotel.hotel.model.Reservation;
import com.hotel.hotel.model.Room;
import com.hotel.hotel.model.User;
import com.hotel.hotel.repo.ReservationRepo;
import com.hotel.hotel.repo.RoomRepo;
import com.hotel.hotel.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepo reservationRepo;

    @Autowired
    private RoomRepo roomRepo;

    @Autowired
    private UserRepo userRepo;

    public Reservation bookRoom(Long roomId, LocalDate start, LocalDate end, String username) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Data wyjazdu nie może być przed datą przyjazdu");
        }

        Room room = roomRepo.findById(roomId).get();
        if (room == null) {
            throw new IllegalArgumentException("Nie znaleziono pokoju o ID: " + roomId);
        }

        List<Reservation> allReservations = reservationRepo.findByRoom(room);
        for (Reservation res : allReservations) {
            if (!(end.isBefore(res.getStartDate()) || start.isAfter(res.getEndDate()))) {
                throw new IllegalArgumentException("Pokój jest już zarezerwowany w tych datach!");
            }
        }

        List<User> users = userRepo.findByUsername(username);
        if (users.isEmpty()) {
            throw new IllegalArgumentException("Nie znaleziono użytkownika");
        }
        User user = users.get(0);

        Reservation reservation = new Reservation(user, room, start, end);
        return reservationRepo.save(reservation);
    }

    public List<Reservation> getUserReservations(String username) {
        List<User> users = userRepo.findByUsername(username);
        if (users.isEmpty()) {
            throw new IllegalArgumentException("Nie znaleziono użytkownika");
        }
        User user = users.get(0);
        return reservationRepo.findByUser(user);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepo.findAll();
    }

    public void deleteReservation(Long id) {
        reservationRepo.deleteById(id);
    }

    public Reservation getReservationById(Long id) {
        Reservation reservation = reservationRepo.findById(id).get();
        if (reservation == null) {
            throw new IllegalArgumentException("Nie znaleziono rezerwacji o ID: " + id);
        }
        return reservation;
    }

    public Reservation updateReservation(Long id, Long roomId, LocalDate start, LocalDate end, String username) {
        Reservation reservation = getReservationById(id);

        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Data wyjazdu nie może być przed datą przyjazdu");
        }

        Room room = roomRepo.findById(roomId).get();
        if (room == null) {
            throw new IllegalArgumentException("Nie znaleziono pokoju o ID: " + roomId);
        }

        List<Reservation> allReservations = reservationRepo.findByRoom(room);
        for (Reservation res : allReservations) {
            if (!res.getId().equals(id)) {
                if (!(end.isBefore(res.getStartDate()) || start.isAfter(res.getEndDate()))) {
                    throw new IllegalArgumentException("Pokój jest już zarezerwowany w tych datach!");
                }
            }
        }

        List<User> users = userRepo.findByUsername(username);
        if (users.isEmpty()) {
            throw new IllegalArgumentException("Nie znaleziono użytkownika");
        }
        User user = users.get(0);

        reservation.setUser(user);
        reservation.setRoom(room);
        reservation.setStartDate(start);
        reservation.setEndDate(end);

        return reservationRepo.save(reservation);
    }
}
