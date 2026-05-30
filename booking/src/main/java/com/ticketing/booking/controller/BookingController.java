package com.ticketing.booking.controller;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.ticketing.booking.kafka.KafkaProducer;
import com.ticketing.booking.model.Booking;
import com.ticketing.booking.model.Ticket;
import com.ticketing.booking.repository.BookingRepository;
import com.ticketing.booking.repository.TicketRepository;

@RestController
@RequestMapping("/booking")
public class BookingController {

    private final BookingRepository repo;
    private final TicketRepository ticketRepo;
    private final KafkaProducer kafkaProducer;

    public BookingController(BookingRepository repo,
                             TicketRepository ticketRepo,
                             KafkaProducer kafkaProducer) {
        this.repo = repo;
        this.ticketRepo = ticketRepo;
        this.kafkaProducer = kafkaProducer;
    }


    @PostMapping
    public Booking create(@RequestBody Booking booking) {

        // 🔐 Ambil username dari JWT
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        // 🎫 Ambil tiket
        Ticket ticket = ticketRepo.findById(booking.getTicketId())
                .orElseThrow(() -> new RuntimeException("Tiket tidak ditemukan"));

        int qty = booking.getQuantity();


        if (qty <= 0) {
            throw new RuntimeException("Quantity harus lebih dari 0");
        }


        if (ticket.getStock() < qty) {
            throw new RuntimeException("Stok tiket tidak cukup");
        }


        ticket.setStock(ticket.getStock() - qty);
        ticketRepo.save(ticket);


        booking.setUserName(username);
        booking.setType(ticket.getType());


        if ("HOTEL".equalsIgnoreCase(ticket.getType())) {

            booking.setDetail(
                    ticket.getName() + " - " + ticket.getCity()
            );

        } else {

            booking.setDetail(
                    ticket.getName() + " (" +
                    ticket.getOrigin() + " → " +
                    ticket.getDestination() + ")"
            );
        }

        booking.setStatus("NEW");

        Booking saved = repo.save(booking);


        kafkaProducer.sendBookingEvent(
                "BOOKING_CREATED: bookingId=" + saved.getId()
        );

        System.out.println("🎫 Booking sukses dibuat | ID: " + saved.getId());

        return saved;
    }

    @GetMapping
    public List<Booking> getAll() {
        return repo.findAll();
}


    @PostMapping("/update-status/{id}/{status}")
    public String updateStatusFlexible(@PathVariable Long id,
                                       @PathVariable String status) {

        Booking booking = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking tidak ditemukan"));


        if (status.equalsIgnoreCase("FAILED")
                || status.equalsIgnoreCase("REFUNDED")) {

            Ticket ticket = ticketRepo.findById(booking.getTicketId())
                    .orElseThrow(() -> new RuntimeException("Tiket tidak ditemukan"));

            ticket.setStock(ticket.getStock() + booking.getQuantity());

            ticketRepo.save(ticket);

            System.out.println("♻️ Stock dikembalikan");
        }

        booking.setStatus(status.toUpperCase());

        repo.save(booking);

        kafkaProducer.sendBookingEvent(
                "BOOKING_" + status.toUpperCase()
                        + ": bookingId=" + booking.getId()
        );

        System.out.println("📌 Booking ID "
                + id
                + " status jadi "
                + status.toUpperCase());

        return "Status updated to " + status.toUpperCase();
    }
}