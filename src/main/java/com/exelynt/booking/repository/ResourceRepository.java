package com.exelynt.booking.repository;

import com.exelynt.booking.entity.BookableResource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<BookableResource, Long> {
}
