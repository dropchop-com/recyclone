package com.dropchop.recyclone.schedule.es.service;

import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.api.model.invoke.CommonExecContext;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleTemplate;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleTemplateMapperProvider;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleTemplateRepository;
import com.dropchop.recyclone.schedule.api.service.ScheduleGenerationLimits;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import lombok.Getter;

import java.util.Collection;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_ES_DEFAULT;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@RequestScoped
@RecycloneType(RECYCLONE_ES_DEFAULT)
public class ScheduleTemplateService extends ElasticScheduleService<ScheduleTemplate, EsScheduleTemplate>
    implements com.dropchop.recyclone.schedule.api.service.ScheduleTemplateService {

  @Inject
  EsScheduleTemplateRepository repository;

  @Inject
  EsScheduleTemplateMapperProvider mapperProvider;

  @Inject
  ScheduleGenerationLimits limits;

  @Inject
  CommonExecContext<ScheduleTemplate, ?> executionContext;

  @Override
  protected void save(Collection<EsScheduleTemplate> entries) {
    entries.forEach(limits::validateTemplate);
    super.save(entries);
  }
}
