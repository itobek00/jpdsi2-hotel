package com.hotel.hotel.controller;




import com.hotel.hotel.model.*;
import com.hotel.hotel.repo.*;
import com.hotel.hotel.service.ReservationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
public class MainController {

    @Autowired private RoomRepo roomRepo;
    @Autowired private ReservationService reservationService;

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("rooms", roomRepo.findAll());
        return "rooms";
    }

    
    @PostMapping("/admin/add-room")
    public String addRoom(@RequestParam String roomNumber, 
                          @RequestParam Double price, 
                          @RequestParam String description) {
        roomRepo.save(new Room(roomNumber, price, description));
        return "redirect:/";
    }

    
    @GetMapping("/admin/delete-room/{id}")
    public String deleteRoom(@PathVariable Long id) {
        roomRepo.deleteById(id);
        return "redirect:/";
    }


    @GetMapping("/admin/edit-room/{id}")
    public String editRoomPage(@PathVariable Long id, Model model) {
        Room room = roomRepo.findById(id).get();
        if (room == null) {
            throw new IllegalArgumentException("Nie znaleziono pokoju o ID: " + id);
        }
        model.addAttribute("room", room);
        return "edit-room";
    }

    
    @PostMapping("/admin/update-room")
    public String updateRoom(@RequestParam Long id,
                             @RequestParam String roomNumber,
                             @RequestParam Double price,
                             @RequestParam String description) {
        Room room = roomRepo.findById(id).get();
        if (room == null) {
            throw new IllegalArgumentException("Nie znaleziono pokoju");
        }
        room.setRoomNumber(roomNumber);
        room.setPrice(price);
        room.setDescription(description);
        roomRepo.save(room);
        return "redirect:/";
    }


    @PostMapping("/book")
    public String bookRoom(@RequestParam Long roomId,
                           @RequestParam String startDate,
                           @RequestParam String endDate,
                           org.springframework.security.core.Authentication auth,
                           Model model) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        try {
            reservationService.bookRoom(roomId, start, end, auth.getName());
            return "redirect:/my-reservations";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("rooms", roomRepo.findAll());
            return "rooms";
        }
    }

    @GetMapping("/my-reservations")
    public String myReservations(Model model, org.springframework.security.core.Authentication auth) {
        model.addAttribute("reservations", reservationService.getUserReservations(auth.getName()));
        return "my-reservations";
    }

    @GetMapping("/admin/reservations")
    public String allReservations(Model model) {
        model.addAttribute("reservations", reservationService.getAllReservations());
        return "admin-reservations";
    }

    @GetMapping("/admin/delete-reservation/{id}")
    public String deleteReservation(@PathVariable Long id, Model model) {
        try {
            reservationService.deleteReservation(id);
            model.addAttribute("success", "Rezerwacja została usunięta");
        } catch (Exception e) {
            model.addAttribute("error", "Błądpodczas usuwania rezerwacji");
        }
        model.addAttribute("reservations", reservationService.getAllReservations());
        return "admin-reservations";
    }

    @GetMapping("/admin/edit-reservation/{id}")
    public String editReservationPage(@PathVariable Long id, Model model) {
        Reservation reservation = reservationService.getReservationById(id);
        model.addAttribute("reservation", reservation);
        model.addAttribute("rooms", roomRepo.findAll());
        return "edit-reservation";
    }

    @PostMapping("/admin/update-reservation")
    public String updateReservation(@RequestParam Long id,
                                   @RequestParam Long roomId,
                                   @RequestParam String startDate,
                                   @RequestParam String endDate,
                                   @RequestParam String username,
                                   Model model) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            reservationService.updateReservation(id, roomId, start, end, username);
            model.addAttribute("success", "Rezerwacja została zaktualizowana");
            model.addAttribute("reservations", reservationService.getAllReservations());
            return "admin-reservations";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("reservation", reservationService.getReservationById(id));
            model.addAttribute("rooms", roomRepo.findAll());
            return "edit-reservation";
        }
    }
}
