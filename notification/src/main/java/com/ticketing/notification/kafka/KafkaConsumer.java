package com.ticketing.notification.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {

    @KafkaListener(topics = "booking-events", groupId = "notif-group")
    public void consume(String message) {

        System.out.println("📩 NOTIFICATION MASUK:");
        System.out.println(message);

        if (message.contains("BOOKING_CREATED")) {
            System.out.println("📧 Email: Booking berhasil dibuat");
        } 
        else if (message.contains("PAYMENT_SUCCESS")) {
            System.out.println("📧 Email: Pembayaran berhasil");
        } 
        else if (message.contains("PAYMENT_FAILED")) {
            System.out.println("📧 Email: Pembayaran gagal");
        } 
        else if (message.contains("REFUND_REQUESTED")) {
            System.out.println("📧 Email: Refund sedang diproses");
        } 
        else if (message.contains("REFUND_COMPLETED")) {
            System.out.println("📧 Email: Refund berhasil");
        }
    }
}