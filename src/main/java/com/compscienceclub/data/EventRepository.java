package com.compscienceclub.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(Event.EventStatus status);
    
    List<Event> findByCategory(String category);
    
    List<Event> findByEventDateBetween(LocalDate start, LocalDate end);
    
    @Query("SELECT e FROM Event e WHERE e.status = 'APPROVED' AND e.eventDate >= :currentDate ORDER BY e.eventDate ASC")
    List<Event> findUpcomingEvents(@Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT e FROM Event e WHERE e.organizer.id = :organizerId ORDER BY e.eventDate DESC")
    List<Event> findByOrganizerId(@Param("organizerId") Long organizerId);
    
    @Query("SELECT e FROM Event e WHERE e.category = :category AND e.status = 'APPROVED' ORDER BY e.eventDate ASC")
    List<Event> findByCategoryAndStatus(@Param("category") String category, @Param("status") Event.EventStatus status);
    
    @Query("SELECT e FROM Event e WHERE e.status = 'APPROVED' AND e.eventDate BETWEEN :startDate AND :endDate ORDER BY e.eventDate ASC")
    List<Event> findByDateRangeAndStatus(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("status") Event.EventStatus status);
}
