package com.hotelio.booking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookingServiceApplication {
  private static final Logger LOGGER = LoggerFactory.getLogger(BookingServiceApplication.class);

  public static void main(String[] args) {
    LOGGER.info("➡️  Booking service START");
    SpringApplication.run(BookingServiceApplication.class, args);
  }
}
