package com.hotelio.bookinghistory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookingHistoryApplication {
  private static final Logger LOGGER = LoggerFactory.getLogger(BookingHistoryApplication.class);
  public static void main(String[] args) {
    LOGGER.info("➡️  Booking history service START");
    SpringApplication.run(BookingHistoryApplication.class, args);
  }
}
