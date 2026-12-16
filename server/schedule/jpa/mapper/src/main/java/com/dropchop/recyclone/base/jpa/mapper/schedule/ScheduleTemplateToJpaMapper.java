package com.dropchop.recyclone.base.jpa.mapper.schedule;

import com.dropchop.recyclone.base.api.mapper.EntityFactoryInvoker;
import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.jpa.mapper.localization.TitleDescriptionTranslationToJpaMapper;
import com.dropchop.recyclone.base.jpa.mapper.tagging.TagToJpaMapper;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleTemplate;
import org.mapstruct.Builder;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Mapper(
    componentModel = "jakarta-cdi",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    builder = @Builder(disableBuilder = true),
    uses = {EntityFactoryInvoker.class, TagToJpaMapper.class, TitleDescriptionTranslationToJpaMapper.class}
)
public interface ScheduleTemplateToJpaMapper extends ScheduleItemToJpaMapper<ScheduleTemplate, JpaScheduleTemplate> {

  @Override
  @Mapping(target = "getFirstTagByType", ignore = true)
  @Mapping(target = "jpaAttributes", ignore = true)
  @Mapping(target = "modified", ignore = true)
  @Mapping(target = "items", ignore = true)
  @Mapping(target = "data", ignore = true)
  JpaScheduleTemplate toEntity(ScheduleTemplate dto, @Context MappingContext context);
}
