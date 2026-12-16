package com.dropchop.recyclone.base.jpa.repo.schedule;

import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleEntry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@ApplicationScoped
public class ScheduleEntryRepository extends ScheduleRepository<JpaScheduleEntry> {

  private final Class<JpaScheduleEntry> rootClass = JpaScheduleEntry.class;

  @Inject
  EntityManager entityManager;

  public List<JpaScheduleEntry> future(Set<UUID> ids, ZonedDateTime from) {
    return entityManager.createQuery(
        "select e from JpaScheduleEntry e where e.template.uuid in :ids and e.start >= :boundary",
        JpaScheduleEntry.class
    ).setParameter("ids", ids).setParameter("boundary", from).getResultList();
  }
}
