package com.dropchop.recyclone.schedule.es.service;

import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.model.security.Constants.Actions;
import com.dropchop.recyclone.base.api.model.security.Constants.Domains;
import com.dropchop.recyclone.base.api.model.utils.Uuid;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleGenerationParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.es.mapper.schedule.ScheduleTemplateToDtoMapper;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleEntry;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleTemplate;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleEntryMapperProvider;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleTemplateRepository;
import com.dropchop.recyclone.schedule.api.service.ScheduleGenerator;
import com.dropchop.recyclone.schedule.api.service.ScheduleValidation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_ES_DEFAULT;

/**
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 12. 2026
 */
@ApplicationScoped
@RecycloneType(RECYCLONE_ES_DEFAULT)
public class ScheduleGenerationService extends ScheduleGenerator
    implements com.dropchop.recyclone.schedule.api.service.ScheduleGenerationService {

  @Inject
  EsScheduleTemplateRepository templates;

  @Inject
  ScheduleTemplateToDtoMapper templateMapper;

  @Inject
  EsScheduleEntryMapperProvider entries;

  @Override
  protected ScheduleTemplate load(UUID id) {
    EsScheduleTemplate template = templates.findById(id);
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
    List<EsScheduleEntry> replacements = generated.stream()
        .map(entry -> entries.getToEntityMapper().toEntity(entry, context))
        .toList();
    ScheduleValidation.validateIntervals(replacements);
    if (!dryRun) {
      List<EsScheduleEntry> previous = entries.getRepository().future(ids, from);
      Set<UUID> existing = new HashSet<>();
      for (EsScheduleEntry entry : previous) {
        require(Domains.Schedule.ENTRY, Actions.DELETE, entry.getUuid());
        existing.add(entry.getUuid());
      }
      List<EsScheduleEntry> inserts = new ArrayList<>();
      List<EsScheduleEntry> updates = new ArrayList<>();
      for (EsScheduleEntry entry : replacements) {
        String key = entry.getTemplate().getUuid() + "/" + entry.getStart().toInstant();
        // The schedule UUID weaver requires a v1 key and derives created from it on assignment.
        ZonedDateTime created = entry.getCreated();
        entry.setUuid(Uuid.fromTimeAndName(entry.getStart().toInstant().toEpochMilli(), key));
        entry.setCreated(created);
        require(Domains.Schedule.ENTRY, Actions.CREATE, entry.getUuid());
        if (existing.remove(entry.getUuid())) {
          updates.add(entry);
        } else {
          inserts.add(entry);
        }
      }
      // A moved occurrence outside the replacement window must never be overwritten by its old key.
      if (!inserts.isEmpty()) {
        entries.getRepository().create(inserts);
      }
      if (!updates.isEmpty()) {
        entries.getRepository().save(updates);
      }
      List<EsScheduleEntry> obsolete = previous.stream().filter(e -> existing.contains(e.getUuid())).toList();
      if (!obsolete.isEmpty()) {
        entries.getRepository().delete(obsolete);
      }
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
