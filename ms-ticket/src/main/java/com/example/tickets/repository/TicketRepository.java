package com.example.tickets.repository;

import org.springframework.data.repository.ListCrudRepository;
import com.example.tickets.repository.entity.Ticket;

public interface TicketRepository extends ListCrudRepository<Ticket, Integer> {
    
}