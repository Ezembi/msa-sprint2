package com.hotelio.booking.dto;

import java.time.Instant;

public record BookingEventDto(
    Long bookingId,
    String userId,
    String hotelId,
    Double price,
    String promoCode,
    Instant createdAt
) {}
