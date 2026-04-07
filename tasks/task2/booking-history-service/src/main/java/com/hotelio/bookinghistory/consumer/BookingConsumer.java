package com.hotelio.bookinghistory.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hotelio.bookinghistory.dto.BookingEventDto;
import com.hotelio.bookinghistory.entity.BookingHistory;
import com.hotelio.bookinghistory.repository.BookingHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class BookingConsumer {
  private static final Logger LOGGER = LoggerFactory.getLogger(BookingConsumer.class);

  private static final String TOPIC = "booking_created";

  private final BookingHistoryRepository bookingHistoryRepository;
  private final ObjectMapper objectMapper;

  public BookingConsumer(BookingHistoryRepository bookingHistoryRepository) {
    this.bookingHistoryRepository = bookingHistoryRepository;
    this.objectMapper = createObjectMapper();
  }

  @KafkaListener(topics = TOPIC, groupId = "history-group")
  public void consume(String message) {
    LOGGER.info("Received Kafka message: {}", message);
    try {
      BookingEventDto event = objectMapper.readValue(message, BookingEventDto.class);
      bookingHistoryRepository.save(dtoToEntity(event));
      LOGGER.info("Kafka message processed success: {}", message);
    } catch (JsonProcessingException e) {
      LOGGER.error("Failed to process Kafka message: {}", message, e);
    }
  }

  private static BookingHistory dtoToEntity(BookingEventDto dto) {
    return new BookingHistory(
        dto.bookingId(),
        dto.userId(),
        dto.hotelId(),
        dto.promoCode(),
        dto.price(),
        dto.createdAt()
    );
  }

  public static ObjectMapper createObjectMapper() {
    return JsonMapper
        .builder()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .configure(SerializationFeature.INDENT_OUTPUT, true)
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        .configure(MapperFeature.USE_ANNOTATIONS, true)
        .addModule(new JavaTimeModule())
        .build();
  }
}
