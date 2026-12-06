package com.propertyflow.propertyflow.repository;

import com.propertyflow.propertyflow.model.Property;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.model.Visit;
import com.propertyflow.propertyflow.model.VisitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    List<Visit> findAllByOrderByStartTimeDesc();

    List<Visit> findByAgentOrderByStartTimeDesc(User agent);

    @Query("""
            select v from Visit v
            where v.agent = :agent
              and v.status = :status
              and v.id <> :excludeId
              and v.startTime < :slotEnd
              and v.endTime > :slotStart
            order by v.startTime
            """)
    List<Visit> findAgentOverlaps(@Param("agent") User agent,
                                  @Param("status") VisitStatus status,
                                  @Param("excludeId") Long excludeId,
                                  @Param("slotStart") LocalDateTime slotStart,
                                  @Param("slotEnd") LocalDateTime slotEnd);

    @Query("""
            select v from Visit v
            where v.property = :property
              and v.status = :status
              and v.id <> :excludeId
              and v.startTime < :slotEnd
              and v.endTime > :slotStart
            order by v.startTime
            """)
    List<Visit> findPropertyOverlaps(@Param("property") Property property,
                                     @Param("status") VisitStatus status,
                                     @Param("excludeId") Long excludeId,
                                     @Param("slotStart") LocalDateTime slotStart,
                                     @Param("slotEnd") LocalDateTime slotEnd);

    default List<Visit> findAgentConflicts(User agent, Long excludeId,
                                           LocalDateTime slotStart, LocalDateTime slotEnd) {
        return findAgentOverlaps(agent, VisitStatus.SCHEDULED,
                excludeId == null ? -1L : excludeId, slotStart, slotEnd);
    }

    default List<Visit> findPropertyConflicts(Property property, Long excludeId,
                                              LocalDateTime slotStart, LocalDateTime slotEnd) {
        return findPropertyOverlaps(property, VisitStatus.SCHEDULED,
                excludeId == null ? -1L : excludeId, slotStart, slotEnd);
    }
}