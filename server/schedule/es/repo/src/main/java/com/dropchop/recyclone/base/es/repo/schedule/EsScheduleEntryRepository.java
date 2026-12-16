package com.dropchop.recyclone.base.es.repo.schedule;

import com.dropchop.recyclone.base.es.model.schedule.EsScheduleEntry;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.Getter;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@ApplicationScoped
public class EsScheduleEntryRepository extends EsScheduleRepository<EsScheduleEntry> {

  private final Class<EsScheduleEntry> rootClass = EsScheduleEntry.class;
}
