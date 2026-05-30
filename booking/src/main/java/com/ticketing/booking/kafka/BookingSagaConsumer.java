package com.ticketing.booking.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.ticketing.booking.model.Booking;
import com.ticketing.booking.model.Ticket;
import com.ticketing.booking.repository.BookingRepository;
import com.ticketing.booking.repository.TicketRepository;

@Component
public class BookingSagaConsumer {

    private final BookingRepository bookingRepo;
    private final TicketRepository ticketRepo;

    public BookingSagaConsumer(BookingRepository bookingRepo,
                               TicketRepository ticketRepo) {
        this.bookingRepo = bookingRepo;
        this.ticketRepo = ticketRepo;
    }

    @KafkaListener(topics = "booking-events", groupId = "booking-group")
    public void consume(String message) {

        System.out.println("📩 EVENT MASUK: " + message);

        // PAYMENT SUCCESS
        if (message.startsWith("PAYMENT_SUCCESS:")) {

            Long bookingId = Long.parseLong(
                    message.split("=")[1]
            );

            Booking booking = bookingRepo.findById(bookingId)
                    .orElseThrow();

            booking.setStatus("PAID");

            bookingRepo.save(booking);

            System.out.println("✅ Booking berhasil dibayar");
        }

        // PAYMENT FAILED (SAGA COMPENSATION)
        if (message.startsWith("PAYMENT_FAILED:")) {

            Long bookingId = Long.parseLong(
                    message.split("=")[1]
            );

            Booking booking = bookingRepo.findById(bookingId)
                    .orElseThrow();

            booking.setStatus("FAILED");

            Ticket ticket = ticketRepo.findById(booking.getTicketId())
                    .orElseThrow();

            // rollback stock
            ticket.setStock(
                    ticket.getStock() + booking.getQuantity()
            );

            ticketRepo.save(ticket);

            bookingRepo.save(booking);

            System.out.println("❌ Payment gagal → stock dikembalikan");
        }
    }
}