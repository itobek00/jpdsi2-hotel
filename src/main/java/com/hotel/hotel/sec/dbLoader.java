package com.hotel.hotel.sec;



import com.hotel.hotel.model.Room;
import com.hotel.hotel.model.User;
import com.hotel.hotel.repo.RoomRepo;
import com.hotel.hotel.repo.UserRepo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class dbLoader {

    @Bean
    public CommandLineRunner initData(UserRepo userRepo, RoomRepo roomRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepo.findByUsername("admin").isEmpty()) {
                userRepo.save(new User("admin", passwordEncoder.encode("admin"), "ROLE_ADMIN"));
                System.out.println("Utworzono admina (admin/admin)");
            }

            if (userRepo.findByUsername("user").isEmpty()) {
                userRepo.save(new User("user", passwordEncoder.encode("user"), "ROLE_USER"));
                System.out.println("Utworzono użytkownika (user/user)");
            }

            if (roomRepo.count() == 0) {
                roomRepo.save(new Room("101", 180.0, "Pokój jednoosobowy"));
                roomRepo.save(new Room("102", 220.0, "Pokój dwuosobowy"));
                roomRepo.save(new Room("201", 280.0, "Penthouse"));
                roomRepo.save(new Room("203", 195.0, "Jednoosobowy Premium"));
                System.out.println("Dodano " + roomRepo.count() + " pokoi do bazy danych");
            }
        };
    }
}
