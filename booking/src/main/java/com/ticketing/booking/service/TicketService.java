package com.ticketing.booking.service;

import com.ticketing.booking.model.Ticket;
import com.ticketing.booking.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repo;

    public TicketService(TicketRepository repo) {
        this.repo = repo;
    }

    public Ticket addTicket(Ticket ticket) {
        return repo.save(ticket);
    }

    public List<Ticket> getAllTickets() {
        return repo.findAll();
    }

    public List<Ticket> getByType(String type) {
        return repo.findByType(type);
    }
}