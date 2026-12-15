package com.dropchop.recyclone.base.es.repo.schedule;

import com.dropchop.recyclone.base.es.model.schedule.EsScheduleTemplate;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.Getter;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@ApplicationScoped
public class EsScheduleTemplateRepository extends EsScheduleRepository<EsScheduleTemplate> {

  private final Class<EsScheduleTemplate> rootClass = EsScheduleTemplate.class;
}
