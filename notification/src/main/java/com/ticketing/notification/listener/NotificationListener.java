package com.ticketing.notification.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    @KafkaListener(topics = "booking-events", groupId = "notif-group")
    public void receiveMessage(String message) {

        if (message.contains("BOOKING_CREATED")) {
            System.out.println("🔔 NOTIF: Tiket berhasil dibuat → " + message);
        } 
        else if (message.contains("PAYMENT_SUCCESS")) {
            System.out.println("🔔 NOTIF: Pembayaran berhasil → " + message);
        } 
        else {
            System.out.println("🔔 NOTIF: " + message);
        }
    }
}