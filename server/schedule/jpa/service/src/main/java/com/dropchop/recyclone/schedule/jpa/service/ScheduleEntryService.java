package com.dropchop.recyclone.schedule.jpa.service;

import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.api.model.invoke.CommonExecContext;
import com.dropchop.recyclone.base.api.service.CrudServiceImpl;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleEntry;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleEntryMapperProvider;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleEntryRepository;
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
public class ScheduleEntryService extends CrudServiceImpl<ScheduleEntry, JpaScheduleEntry, UUID>
    implements com.dropchop.recyclone.schedule.api.service.ScheduleEntryService {

  @Inject
  ScheduleEntryRepository repository;

  @Inject
  ScheduleEntryMapperProvider mapperProvider;

  @Inject
  CommonExecContext<ScheduleEntry, ?> executionContext;

  @Override
  protected void save(Collection<JpaScheduleEntry> entries) {
    ScheduleValidation.validateIntervals(entries);
    super.save(entries);
  }
}
