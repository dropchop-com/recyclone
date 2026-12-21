package com.dropchop.recyclone.base.jpa.repo.schedule;

import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleTemplate;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.Getter;

import java.util.UUID;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@ApplicationScoped
public class ScheduleTemplateRepository extends ScheduleRepository<JpaScheduleTemplate> {

  private final Class<JpaScheduleTemplate> rootClass = JpaScheduleTemplate.class;

  @Inject
  EntityManager entityManager;

  public JpaScheduleTemplate lock(UUID id) {
    return entityManager.find(JpaScheduleTemplate.class, id, LockModeType.PESSIMISTIC_WRITE);
  }
}
