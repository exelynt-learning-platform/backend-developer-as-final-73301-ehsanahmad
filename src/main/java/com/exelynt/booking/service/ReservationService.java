package com.exelynt.booking.service;

import com.exelynt.booking.dto.request.ReservationRequest;
import com.exelynt.booking.dto.request.ReservationStatusUpdateRequest;
import com.exelynt.booking.dto.response.PageResponse;
import com.exelynt.booking.dto.response.ReservationResponse;
import com.exelynt.booking.entity.BookableResource;
import com.exelynt.booking.entity.Reservation;
import com.exelynt.booking.entity.ReservationStatus;
import com.exelynt.booking.entity.User;
import com.exelynt.booking.exception.ForbiddenOperationException;
import com.exelynt.booking.exception.ResourceNotFoundException;
import com.exelynt.booking.repository.ReservationRepository;
import com.exelynt.booking.repository.ResourceRepository;
import com.exelynt.booking.repository.UserRepository;
import com.exelynt.booking.security.SecurityUtils;
import com.exelynt.booking.security.UserPrincipal;
import com.exelynt.booking.util.ReservationSpecifications;
import com.exelynt.booking.util.SortUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {

    /** Whitelist of fields client is allowed to sort reservations by (fixes unvalidated-sort bug). */
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "price", "startTime", "endTime", "status");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public ReservationResponse create(ReservationRequest request) {
        BookableResource resource = resourceRepository.findById(request.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resource not found with id: " + request.getResourceId()));

        if (!resource.isAvailable()) {
            throw new IllegalArgumentException("Resource is not available for booking");
        }

        // Identity ALWAYS comes from the authenticated principal, never from the request body.
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user no longer exists"));

        BigDecimal price = computePrice(resource.getPricePerHour(), request.getStartTime(), request.getEndTime());

        Reservation reservation = Reservation.builder()
                .resource(resource)
                .user(user)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(ReservationStatus.PENDING)
                .price(price)
                .build();

        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        Reservation reservation = getOrThrow(id);
        assertCanView(reservation);
        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> findAll(ReservationStatus status, BigDecimal minPrice,
                                                       BigDecimal maxPrice, int page, int size, String sortParam) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be >= 0");
        }
        if (size <= 0 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }

        Sort sort = SortUtils.buildSort(sortParam, ALLOWED_SORT_FIELDS, DEFAULT_SORT);
        Pageable pageable = PageRequest.of(page, size, sort);

        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        Long ownerFilter = "ADMIN".equals(currentUser.getRole()) ? null : currentUser.getId();

        Specification<Reservation> spec = ReservationSpecifications.combine(
                ReservationSpecifications.belongsToUser(ownerFilter),
                ReservationSpecifications.combine(
                        ReservationSpecifications.hasStatus(status),
                        ReservationSpecifications.combine(
                                ReservationSpecifications.hasMinPrice(minPrice),
                                ReservationSpecifications.hasMaxPrice(maxPrice))));

        Page<Reservation> resultPage = reservationRepository.findAll(spec, pageable);
        return PageResponse.from(resultPage.map(this::toResponse));
    }

    public ReservationResponse updateStatus(Long id, ReservationStatusUpdateRequest request) {
        Reservation reservation = getOrThrow(id);
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = reservation.getUser().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenOperationException("You may only modify your own reservations");
        }

        if (!isAdmin) {
            // Regular users may only cancel their own still-pending reservation.
            boolean allowedTransition = reservation.getStatus() == ReservationStatus.PENDING
                    && request.getStatus() == ReservationStatus.CANCELLED;
            if (!allowedTransition) {
                throw new ForbiddenOperationException(
                        "Users may only cancel their own reservations while status is PENDING");
            }
        }

        reservation.setStatus(request.getStatus());
        return toResponse(reservationRepository.save(reservation));
    }

    public void delete(Long id) {
        Reservation reservation = getOrThrow(id);
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = reservation.getUser().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenOperationException("You may only delete your own reservations");
        }
        if (!isAdmin && reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ForbiddenOperationException("Users may only delete reservations that are still PENDING");
        }
        reservationRepository.delete(reservation);
    }

    private void assertCanView(Reservation reservation) {
        UserPrincipal currentUser = SecurityUtils.getCurrentUser();
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        boolean isOwner = reservation.getUser().getId().equals(currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new ForbiddenOperationException("You may only view your own reservations");
        }
    }

    private Reservation getOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private BigDecimal computePrice(BigDecimal pricePerHour, LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
        return pricePerHour.multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }

    private ReservationResponse toResponse(Reservation r) {
        return ReservationResponse.builder()
                .id(r.getId())
                .resourceId(r.getResource().getId())
                .resourceName(r.getResource().getName())
                .userId(r.getUser().getId())
                .username(r.getUser().getUsername())
                .startTime(r.getStartTime())
                .endTime(r.getEndTime())
                .status(r.getStatus())
                .price(r.getPrice())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
