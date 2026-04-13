package com.hotelio.booking.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hotelio.booking.dto.BookingEventDto;
import com.hotelio.booking.entity.Booking;
import com.hotelio.booking.repository.BookingRepository;
import com.hotelio.proto.booking.BookingListRequest;
import com.hotelio.proto.booking.BookingListResponse;
import com.hotelio.proto.booking.BookingRequest;
import com.hotelio.proto.booking.BookingResponse;
import com.hotelio.proto.booking.BookingServiceGrpc;
import io.grpc.stub.StreamObserver;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;

@GrpcService
public class BookingService extends BookingServiceGrpc.BookingServiceImplBase {

  private static final Logger LOGGER = LoggerFactory.getLogger(BookingService.class);

  private static final String TOPIC = "booking_created";

  private final BookingRepository bookingRepository;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;

  public BookingService(BookingRepository bookingRepository, KafkaTemplate<String, String> kafkaTemplate) {
    this.bookingRepository = bookingRepository;
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = createObjectMapper();
  }

  @Override
  public void createBooking(BookingRequest request, StreamObserver<BookingResponse> responseObserver) {
    String userId = request.getUserId();
    String hotelId = request.getHotelId();
    String promoCode = request.getPromoCode();
    LOGGER.info("Creating booking: [userId = {}, hotelId = {}, promoCode = {}]", userId, hotelId, promoCode);

    double discountPercent = 0.0;
    double price = 100.0;

    if (promoCode != null && !promoCode.isBlank()) {
      discountPercent = 20.0;
      price = 80.0;
    }

    Booking booking = bookingRepository.save(new Booking(userId, hotelId, promoCode, discountPercent, price));

    sendToKafka(booking);

    responseObserver.onNext(entityToDto(booking));
    responseObserver.onCompleted();
  }

  @Override
  public void listBookings(BookingListRequest request, StreamObserver<BookingListResponse> responseObserver) {
    String userId = request.getUserId();

    LOGGER.info("Get list bookings for user {}", userId);

    List<Booking> bookings = Optional
        .ofNullable(userId)
        .map(bookingRepository::findByUserId)
        .orElseGet(bookingRepository::findAll);

    List<BookingResponse> bookingDto = bookings
        .stream()
        .map(
            booking -> BookingResponse
                .newBuilder()
                .setId(booking.getId().toString())
                .setUserId(booking.getUserId())
                .setHotelId(booking.getHotelId())
                .setPromoCode(getOrDefault(booking.getPromoCode(), ""))
                .setDiscountPercent(getOrDefault(booking.getDiscountPercent(), 0.0))
                .setPrice(booking.getPrice())
                .setCreatedAt(Optional.ofNullable(booking.getCreatedAt()).map(Instant::toString).orElse(""))
                .build()
        ).toList();

    BookingListResponse responseDto = BookingListResponse
        .newBuilder()
        .addAllBookings(bookingDto)
        .build();

    responseObserver.onNext(responseDto);
    responseObserver.onCompleted();
  }

  private void sendToKafka(Booking booking) {
    try {
      BookingEventDto event = new BookingEventDto(
          booking.getId(),
          booking.getUserId(),
          booking.getHotelId(),
          booking.getPrice(),
          booking.getPromoCode(),
          booking.getCreatedAt()
      );
      kafkaTemplate.send(TOPIC, objectMapper.writeValueAsString(event));
      LOGGER.info("Successfully sent booking event: {}", event);
    } catch (Exception e) {
      LOGGER.error("Failed to send booking event", e);
    }
  }

  private static BookingResponse entityToDto(Booking booking) {
    return BookingResponse.newBuilder()
        .setId(String.valueOf(booking.getId()))
        .setUserId(booking.getUserId())
        .setHotelId(booking.getHotelId())
        .setPromoCode(getOrDefault(booking.getPromoCode(), ""))
        .setDiscountPercent(booking.getDiscountPercent())
        .setPrice(booking.getPrice())
        .setCreatedAt(booking.getCreatedAt().toString())
        .build();
  }

  private static <T> T getOrDefault(T nullable, T def) {
    return Optional.ofNullable(nullable).orElse(def);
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
