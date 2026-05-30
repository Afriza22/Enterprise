package com.ticketing.payment.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final String BOOKING_URL =
            "http://localhost:8080/booking/update-status/";


    @PostMapping("/{bookingId}")
    public String pay(@PathVariable Long bookingId,
                      @RequestHeader("Authorization") String token) {

        return updateBookingStatus(
                bookingId,
                "PAID",
                token,
                "💳 Payment sukses"
        );
    }

    @PostMapping("/fail/{bookingId}")
    public String failedPayment(@PathVariable Long bookingId,
                                @RequestHeader("Authorization") String token) {

        return updateBookingStatus(
                bookingId,
                "FAILED",
                token,
                "❌ Payment gagal"
        );
    }


    @PostMapping("/refund/{bookingId}")
    public String refund(@PathVariable Long bookingId,
                         @RequestHeader("Authorization") String token) {

        return updateBookingStatus(
                bookingId,
                "REFUNDED",
                token,
                "💸 Refund selesai"
        );
    }


    private String updateBookingStatus(Long bookingId,
                                       String status,
                                       String token,
                                       String logMessage) {

        RestTemplate restTemplate = new RestTemplate();

        String url =
                BOOKING_URL + bookingId + "/" + status;

        HttpHeaders headers = new HttpHeaders();

        headers.set("Authorization", token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity =
                new HttpEntity<>(null, headers);

        try {

            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );


            kafkaTemplate.send(
                    "booking-events",
                    "PAYMENT_" + status + ": bookingId=" + bookingId
            );

            System.out.println(logMessage + " | ID: " + bookingId);

            return "Status " + status;

        } catch (Exception e) {

            return "Gagal update booking: " + e.getMessage();
        }
    }
}