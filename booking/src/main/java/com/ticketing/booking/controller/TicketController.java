package com.ticketing.booking.controller;

import com.ticketing.booking.model.Ticket;
import com.ticketing.booking.service.TicketService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }


    @PostMapping
    public Ticket add(@RequestBody Ticket ticket) {
        return service.addTicket(ticket);
    }


    @GetMapping
    public List<Ticket> getAll() {
        return service.getAllTickets();
    }


    @GetMapping("/{type}")
    public List<Ticket> getByType(@PathVariable String type) {
        return service.getByType(type.toUpperCase());
    }
}