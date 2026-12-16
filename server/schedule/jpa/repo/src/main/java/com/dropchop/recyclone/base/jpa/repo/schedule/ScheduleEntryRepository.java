package com.dropchop.recyclone.base.jpa.repo.schedule;

import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleEntry;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.Getter;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@ApplicationScoped
public class ScheduleEntryRepository extends ScheduleRepository<JpaScheduleEntry> {

  private final Class<JpaScheduleEntry> rootClass = JpaScheduleEntry.class;
}
