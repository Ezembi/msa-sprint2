package com.hotelio.bookinghistory.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "booking_history")
public class BookingHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long bookingId;

  private String userId;
  private String hotelId;
  private String promoCode;
  private Double price;
  private Instant createdAt;

  public BookingHistory() {
  }

  public BookingHistory(Long bookingId, String userId, String hotelId, String promoCode, Double price, Instant createdAt) {
    this.bookingId = bookingId;
    this.userId = userId;
    this.hotelId = hotelId;
    this.promoCode = promoCode;
    this.price = price;
    this.createdAt = createdAt;
  }

  @PrePersist
  private void prePersist() {
    createdAt = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getBookingId() {
    return bookingId;
  }

  public void setBookingId(Long bookingId) {
    this.bookingId = bookingId;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public String getHotelId() {
    return hotelId;
  }

  public void setHotelId(String hotelId) {
    this.hotelId = hotelId;
  }

  public Double getPrice() {
    return price;
  }

  public void setPrice(Double price) {
    this.price = price;
  }

  public String getPromoCode() {
    return promoCode;
  }

  public void setPromoCode(String promoCode) {
    this.promoCode = promoCode;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }
}
