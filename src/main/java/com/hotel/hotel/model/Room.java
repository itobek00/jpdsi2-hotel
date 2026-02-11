package com.hotel.hotel.model;

import jakarta.persistence.*;

@Entity
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String roomNumber;
    private Double price;
    private String description;

    public Room() {}

    public Room(String roomNumber, Double price, String description) {
        this.roomNumber = roomNumber;
        this.price = price;
        this.description = description;

    }


    
    public Long getId() { return id; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Room{id=" + id + ", number='" + roomNumber + "', price=" + price + "}";
    }
}
