package com.dropchop.recyclone.base.es.mapper.schedule;

import com.dropchop.recyclone.base.api.mapper.EntityFactoryInvoker;
import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.mapper.ToEntityMapper;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.es.mapper.localization.TitleDescriptionTranslationToEsMapper;
import com.dropchop.recyclone.base.es.mapper.tagging.TagToEsMapper;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleData;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleItem;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleTemplate;
import org.mapstruct.Builder;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Mapper(
    componentModel = "jakarta-cdi",
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    builder = @Builder(disableBuilder = true),
    uses = {EntityFactoryInvoker.class, TagToEsMapper.class, TitleDescriptionTranslationToEsMapper.class}
)
public interface ScheduleTemplateToEsMapper extends ToEntityMapper<ScheduleTemplate, EsScheduleTemplate> {

  @Override
  @Mapping(target = "getFirstTagByType", ignore = true)
  @Mapping(target = "esAttributes", ignore = true)
  @Mapping(target = "modified", ignore = true)
  EsScheduleTemplate toEntity(ScheduleTemplate dto, @Context MappingContext context);

  @Mapping(target = "esAttributes", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  EsScheduleItem mapEntry(ScheduleItem source, @Context MappingContext context);

  @Mapping(target = "esAttributes", ignore = true)
  @Mapping(target = "getFirstTagByType", ignore = true)
  EsScheduleData mapData(ScheduleData source, @Context MappingContext context);
}
