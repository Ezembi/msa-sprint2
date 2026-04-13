package com.hotelio.bookinghistory.repository;

import com.hotelio.bookinghistory.entity.BookingHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingHistoryRepository extends JpaRepository<BookingHistory, Long> {
}
