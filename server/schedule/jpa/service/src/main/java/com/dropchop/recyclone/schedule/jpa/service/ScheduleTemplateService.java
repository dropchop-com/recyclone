package com.dropchop.recyclone.schedule.jpa.service;

import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.api.model.invoke.CommonExecContext;
import com.dropchop.recyclone.base.api.service.CrudServiceImpl;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleTemplate;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleTemplateMapperProvider;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleTemplateRepository;
import com.dropchop.recyclone.schedule.api.service.ScheduleGenerationLimits;
import com.dropchop.recyclone.schedule.api.service.ScheduleValidation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import lombok.Getter;

import java.util.Collection;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_DEFAULT;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@RequestScoped
@RecycloneType(RECYCLONE_DEFAULT)
public class ScheduleTemplateService extends CrudServiceImpl<ScheduleTemplate, JpaScheduleTemplate, UUID>
    implements com.dropchop.recyclone.schedule.api.service.ScheduleTemplateService {

  @Inject
  ScheduleTemplateRepository repository;

  @Inject
  ScheduleTemplateMapperProvider mapperProvider;

  @Inject
  ScheduleGenerationLimits limits;

  @Inject
  CommonExecContext<ScheduleTemplate, ?> executionContext;

  @Override
  protected void save(Collection<JpaScheduleTemplate> entries) {
    ScheduleValidation.validateIntervals(entries);
    entries.forEach(limits::validateTemplate);
    super.save(entries);
  }
}
