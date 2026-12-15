package com.dropchop.recyclone.base.jpa.mapper.schedule;

import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.mapper.ToDtoManipulator;
import com.dropchop.recyclone.base.api.mapper.ToDtoMapper;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.jpa.mapper.tagging.TagToDtoMapper;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleData;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleItem;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleEntry;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleTemplate;
import org.mapstruct.BeanMapping;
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
public interface ScheduleEntryToDtoMapper extends ToDtoMapper<ScheduleEntry, JpaScheduleEntry> {

  @Override
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  ScheduleEntry toDto(JpaScheduleEntry entity, @Context MappingContext context);

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "uuid", source = "uuid")
  ScheduleTemplate templateReference(JpaScheduleTemplate template, @Context MappingContext context);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  ScheduleItem mapEntry(JpaScheduleItem source, @Context MappingContext context);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  ScheduleData mapData(JpaScheduleData source, @Context MappingContext context);
}
