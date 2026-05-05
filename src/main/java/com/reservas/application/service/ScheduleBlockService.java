package com.reservas.application.service;

import com.reservas.domain.exception.ConflictWithConfirmedReservationException;
import com.reservas.domain.exception.DomainException;
import com.reservas.domain.model.*;
import com.reservas.domain.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ScheduleBlockService {

    private final ScheduleBlockRepository scheduleBlockRepository;
    private final ReservationRepository reservationRepository;
    private final TimeSlotRepository timeSlotRepository;

    public ScheduleBlockService(ScheduleBlockRepository scheduleBlockRepository,
                                ReservationRepository reservationRepository,
                                TimeSlotRepository timeSlotRepository) {
        this.scheduleBlockRepository = scheduleBlockRepository;
        this.reservationRepository = reservationRepository;
        this.timeSlotRepository = timeSlotRepository;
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
        ScheduleBlock saved = scheduleBlockRepository.save(block);

        List<TimeSlot> slots = timeSlotRepository.findByResourceIdAndDate(resourceId, date);
        for (TimeSlot slot : slots) {
            if (slot.overlapsWith(startTime, endTime)) {
                slot.setBlocked(true);
                timeSlotRepository.save(slot);
            }
        }

        return saved;
    }

    @Transactional
    public void deleteBlock(UUID blockId) {
        ScheduleBlock block = scheduleBlockRepository.findById(blockId)
                .orElseThrow(() -> new DomainException("BLOCK_NOT_FOUND", "Schedule block not found"));

        scheduleBlockRepository.deleteById(blockId);

        List<TimeSlot> slots = timeSlotRepository.findByResourceIdAndDate(block.getResourceId(), block.getDate());
        for (TimeSlot slot : slots) {
            if (slot.overlapsWith(block.getStartTime(), block.getEndTime())) {
                slot.setBlocked(false);
                timeSlotRepository.save(slot);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<ScheduleBlock> getBlocksByResource(UUID resourceId) {
        return scheduleBlockRepository.findByResourceId(resourceId);
    }
}
