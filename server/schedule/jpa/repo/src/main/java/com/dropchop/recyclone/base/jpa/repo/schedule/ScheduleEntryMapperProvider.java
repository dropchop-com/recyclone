package com.dropchop.recyclone.base.jpa.repo.schedule;

import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.mapper.SetEntityUuid;
import com.dropchop.recyclone.base.api.model.invoke.CommonExecContext;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.api.repo.FilteringMapperProvider;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.jpa.mapper.schedule.ScheduleEntryToDtoMapper;
import com.dropchop.recyclone.base.jpa.mapper.schedule.ScheduleEntryToJpaMapper;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleEntry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.Getter;

import java.util.UUID;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@ApplicationScoped
public class ScheduleEntryMapperProvider extends FilteringMapperProvider<ScheduleEntry, JpaScheduleEntry, UUID> {

  @Inject
  ScheduleEntryRepository repository;

  @Inject
  ScheduleEntryToDtoMapper toDtoMapper;

  @Inject
  ScheduleEntryToJpaMapper toEntityMapper;

  @Override
  public MappingContext getMappingContextForModify(CommonExecContext<?, ?> sourceContext) {
    return super.getMappingContextForModify(sourceContext, ScheduleItem.class)
        .afterMapping(new SetEntityUuid(ScheduleItem.class, ScheduleData.class));
  }
}
