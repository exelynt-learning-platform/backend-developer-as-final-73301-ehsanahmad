package com.booking.repository;

import org.springframework.data.jpa.repository.*;

import com.booking.entity.*;

import java.math.BigDecimal;
import java.util.*;

public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {
	List<Reservation> findByUserId(Long userId);
}
