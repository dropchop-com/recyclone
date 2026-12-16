package com.dropchop.recyclone.schedule.jpa.service;

import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.model.security.Constants.Actions;
import com.dropchop.recyclone.base.api.model.security.Constants.Domains;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleGenerationParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.jpa.mapper.schedule.ScheduleTemplateToDtoMapper;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleEntry;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleTemplate;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleEntryMapperProvider;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleTemplateRepository;
import com.dropchop.recyclone.schedule.api.service.ScheduleGenerator;
import com.dropchop.recyclone.schedule.api.service.ScheduleValidation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_DEFAULT;

/**
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 12. 2026
 */
@ApplicationScoped
@RecycloneType(RECYCLONE_DEFAULT)
@Transactional
public class ScheduleGenerationService extends ScheduleGenerator
    implements com.dropchop.recyclone.schedule.api.service.ScheduleGenerationService {

  @Inject
  ScheduleTemplateRepository templates;

  @Inject
  ScheduleTemplateToDtoMapper templateMapper;

  @Inject
  ScheduleEntryMapperProvider entries;

  @Override
  protected ScheduleTemplate load(UUID id) {
    JpaScheduleTemplate template = templates.lock(id);
    return template == null ? null : templateMapper.toDto(template, new MappingContext());
  }

  @Override
  protected List<ScheduleEntry> replace(
      Set<UUID> ids,
      ZonedDateTime from,
      List<ScheduleEntry> generated,
      boolean dryRun
  ) {
    MappingContext context = createContext();
    List<JpaScheduleEntry> replacements = generated.stream()
        .map(entry -> entries.getToEntityMapper().toEntity(entry, context))
        .toList();
    ScheduleValidation.validateIntervals(replacements);
    if (!dryRun) {
      List<JpaScheduleEntry> previous = entries.getRepository().future(ids, from);
      previous.forEach(entry -> require(Domains.Schedule.ENTRY, Actions.DELETE, entry.getUuid()));
      replacements.forEach(entry -> require(Domains.Schedule.ENTRY, Actions.CREATE, entry.getUuid()));
      entries.getRepository().delete(previous);
      entries.getRepository().save(replacements);
    }
    return replacements.stream()
        .map(entry -> entries.getToDtoMapper().toDto(entry, new MappingContext()))
        .toList();
  }

  @Override
  public Result<ScheduleEntry> generate(ScheduleGenerationParams params) {
    return generateEntries(params);
  }
}
