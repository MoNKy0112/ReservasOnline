package com.reservas.application.service;

import com.reservas.domain.exception.ConflictWithConfirmedReservationException;
import com.reservas.domain.exception.DomainException;
import com.reservas.domain.model.*;
import com.reservas.domain.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class ScheduleBlockService {

    private final ScheduleBlockRepository scheduleBlockRepository;
    private final ReservationRepository reservationRepository;

    public ScheduleBlockService(ScheduleBlockRepository scheduleBlockRepository,
                                ReservationRepository reservationRepository) {
        this.scheduleBlockRepository = scheduleBlockRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public ScheduleBlock createBlock(UUID resourceId, LocalDate date, LocalTime startTime,
                                     LocalTime endTime, BlockReason reason) {
        List<Reservation> confirmed = reservationRepository.findByResourceIdAndDate(resourceId, date)
                .stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED)
                .toList();

        for (Reservation r : confirmed) {
            if (r.overlapsWith(date, startTime, endTime)) {
                throw new ConflictWithConfirmedReservationException(
                        "Cannot block: confirmed reservation exists from " + r.getStartTime() + " to " + r.getEndTime());
            }
        }

        List<ScheduleBlock> existingBlocks = scheduleBlockRepository.findByResourceIdAndDate(resourceId, date);
        for (ScheduleBlock block : existingBlocks) {
            if (block.overlapsWith(date, startTime, endTime)) {
                throw new DomainException("BLOCK_OVERLAP", "Another block already exists for this time range");
            }
        }

        List<Reservation> pending = reservationRepository.findByResourceIdAndDate(resourceId, date)
                .stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING_PAYMENT)
                .filter(r -> r.overlapsWith(date, startTime, endTime))
                .toList();

        for (Reservation r : pending) {
            r.cancel();
            reservationRepository.save(r);
        }

        ScheduleBlock block = new ScheduleBlock(resourceId, date, startTime, endTime, reason);
        return scheduleBlockRepository.save(block);
    }

    @Transactional
    public void deleteBlock(UUID blockId) {
        scheduleBlockRepository.findById(blockId)
                .orElseThrow(() -> new DomainException("BLOCK_NOT_FOUND", "Schedule block not found"));
        scheduleBlockRepository.deleteById(blockId);
    }

    @Transactional(readOnly = true)
    public List<ScheduleBlock> getBlocksByResource(UUID resourceId) {
        return scheduleBlockRepository.findByResourceId(resourceId);
    }
}
