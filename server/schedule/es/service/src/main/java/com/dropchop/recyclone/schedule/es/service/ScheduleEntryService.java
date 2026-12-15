package com.dropchop.recyclone.schedule.es.service;

import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.api.model.invoke.CommonExecContext;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleEntry;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleEntryMapperProvider;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleEntryRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import lombok.Getter;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_ES_DEFAULT;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@RequestScoped
@RecycloneType(RECYCLONE_ES_DEFAULT)
public class ScheduleEntryService extends ElasticScheduleService<ScheduleEntry, EsScheduleEntry>
    implements com.dropchop.recyclone.schedule.api.service.ScheduleEntryService {

  @Inject
  EsScheduleEntryRepository repository;

  @Inject
  EsScheduleEntryMapperProvider mapperProvider;

  @Inject
  CommonExecContext<ScheduleEntry, ?> executionContext;
}
