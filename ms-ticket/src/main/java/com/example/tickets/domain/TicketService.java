package com.example.tickets.domain;

import java.util.HashSet;

import org.springframework.stereotype.Service;

import com.example.tickets.controller.dto.NewTicketDTO;
import com.example.tickets.controller.dto.UpdateTicketStatusDTO;
import com.example.tickets.repository.TicketRepository;
import com.example.tickets.repository.entity.Ticket;
import com.example.tickets.repository.entity.TicketStatus;

import jakarta.transaction.Transactional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public Ticket createTicket(NewTicketDTO dto) {

        Ticket ticket = new Ticket();

        ticket.setCreatorEmail(dto.creatorEmail());
        ticket.setRecipientEmail(dto.recipientEmail());

        if (dto.observerEmails() != null) {
            ticket.setObserverEmails(new HashSet<>(dto.observerEmails()));
        }

        ticket.setSubject(dto.subject());
        ticket.setAction(dto.action());
        ticket.setDetails(dto.details());
        ticket.setLocation(dto.location());

        ticket.setStatus(TicketStatus.PENDENTE);

        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket updateTicketStatus(Integer ticketId, UpdateTicketStatusDTO dto) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket não encontrado: " + ticketId));

        switch (dto.newStatus()) {
            case ANDAMENTO:
                if (dto.responsibleEmail() == null || dto.responsibleEmail().isBlank()) {
                    throw new IllegalArgumentException("Para mover para 'ANDAMENTO', um responsável é obrigatório.");
                }
                ticket.setResponsibleEmail(dto.responsibleEmail());
                ticket.setCancellationReason(null);
                break;

            case CANCELADO:
                if (dto.cancellationReason() == null || dto.cancellationReason().isBlank()) {
                    throw new IllegalArgumentException("Para 'CANCELAR', um motivo é obrigatório.");
                }
                ticket.setCancellationReason(dto.cancellationReason());
                ticket.setResponsibleEmail(null);
                break;

            case CONCLUIDO:
                if (ticket.getResponsibleEmail() == null) {
                    throw new IllegalArgumentException(
                            "Um ticket só pode ser 'CONCLUÍDO' se tiver um responsável (status 'ANDAMENTO' prévio).");
                }
                ticket.setCancellationReason(null);
                break;

            case PENDENTE:
                ticket.setResponsibleEmail(null);
                ticket.setCancellationReason(null);
                break;
        }

        ticket.setStatus(dto.newStatus());
        return ticketRepository.save(ticket);
    }
}