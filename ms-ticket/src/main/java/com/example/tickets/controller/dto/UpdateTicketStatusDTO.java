package com.example.tickets.controller.dto;

import com.example.tickets.repository.entity.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusDTO(
    @NotNull TicketStatus newStatus,
    String responsibleEmail,
    String cancellationReason
) {
}