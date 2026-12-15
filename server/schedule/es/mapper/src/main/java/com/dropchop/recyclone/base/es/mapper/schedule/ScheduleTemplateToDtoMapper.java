package com.dropchop.recyclone.base.es.mapper.schedule;

import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.mapper.ToDtoManipulator;
import com.dropchop.recyclone.base.api.mapper.ToDtoMapper;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.es.mapper.tagging.TagToDtoMapper;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleData;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleItem;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleTemplate;
import org.mapstruct.Builder;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Mapper(
    componentModel = "jakarta-cdi",
    builder = @Builder(disableBuilder = true),
    uses = {ToDtoManipulator.class, TagToDtoMapper.class}
)
public interface ScheduleTemplateToDtoMapper extends ToDtoMapper<ScheduleTemplate, EsScheduleTemplate> {

  @Override
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  ScheduleTemplate toDto(EsScheduleTemplate entity, @Context MappingContext context);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  ScheduleItem mapEntry(EsScheduleItem source, @Context MappingContext context);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  ScheduleData mapData(EsScheduleData source, @Context MappingContext context);
}
