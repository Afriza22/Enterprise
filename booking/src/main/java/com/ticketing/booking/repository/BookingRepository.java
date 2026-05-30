package com.ticketing.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ticketing.booking.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {}