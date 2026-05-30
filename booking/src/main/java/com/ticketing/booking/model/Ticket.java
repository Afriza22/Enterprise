package com.ticketing.booking.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonInclude;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL) // 🔥 biar field null gak tampil
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type; 
    private String name;
    private int stock;

    private String city;
    private String origin;
    private String destination;

    public Ticket() {}

    public Ticket(String type, String name, int stock, String city, String origin, String destination) {
        this.type = type;
        this.name = name;
        this.stock = stock;
        this.city = city;
        this.origin = origin;
        this.destination = destination;
    }

    // GETTER
    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public int getStock() {
        return stock;
    }

    public String getCity() {
        return city;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    // SETTER
    public void setType(String type) {
        this.type = type;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }
}