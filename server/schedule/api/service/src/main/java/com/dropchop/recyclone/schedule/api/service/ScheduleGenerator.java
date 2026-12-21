package com.dropchop.recyclone.schedule.api.service;

import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.mapper.SetEntityModification;
import com.dropchop.recyclone.base.api.mapper.SetEntityUuid;
import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.api.model.security.Constants.Actions;
import com.dropchop.recyclone.base.api.model.security.Constants.Domains;
import com.dropchop.recyclone.base.api.model.security.Constants.Permission;
import com.dropchop.recyclone.base.api.service.security.AuthorizationService;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleGenerationParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import jakarta.inject.Inject;
import net.fortuna.ical4j.model.Recur;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.security.Constants.PERM_DELIM;

/**
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 12. 2026
 */
public abstract class ScheduleGenerator {

  // Reserve one hit so the Elasticsearch repository can detect truncated replacement sets.
  private static final int LIMIT = 9999;

  @Inject
  AuthorizationService authorization;

  @Inject
  ScheduleGenerationLimits limits;

  @Inject
  @ConfigProperty(name = "recyclone.schedule.entry-generate-horizon", defaultValue = "P7D")
  Duration defaultHorizon;

  @Inject
  @ConfigProperty(name = "recyclone.schedule.time-zone")
  Optional<String> defaultTimeZone;

  protected abstract ScheduleTemplate load(UUID id);

  protected abstract List<ScheduleEntry> replace(
      Set<UUID> ids,
      ZonedDateTime from,
      List<ScheduleEntry> entries,
      boolean dryRun
  );

  protected void require(String domain, String action, UUID id) {
    if (!authorization.isPermitted(Permission.compose(domain, action, id.toString()))) {
      throw new ServiceException(ErrorCode.insufficient_permissions_error, "Schedule operation not permitted");
    }
  }

  protected MappingContext createContext() {
    MappingContext context = new MappingContext()
        .afterMapping(new SetEntityModification(ScheduleItem.class))
        .afterMapping(new SetEntityUuid(ScheduleItem.class, ScheduleData.class));
    context.setRequiredPermissions(List.of(Domains.Schedule.ENTRY + PERM_DELIM + Actions.CREATE));
    return context;
  }

  private static ServiceException invalid(String message) {
    return new ServiceException(ErrorCode.data_validation_error, message);
  }

  private static Set<UUID> identifiers(ScheduleGenerationParams params) {
    if (params == null || params.getIdentifiers() == null || params.getIdentifiers().isEmpty()) {
      throw invalid("Template identifiers are required");
    }
    Set<UUID> ids = new TreeSet<>();
    for (String id : params.getIdentifiers()) {
      try {
        UUID uuid = id == null ? null : UUID.fromString(id);
        if (uuid == null || !uuid.toString().equalsIgnoreCase(id)) {
          throw invalid("Invalid template identifier");
        }
        ids.add(uuid);
      } catch (IllegalArgumentException ex) {
        throw invalid("Invalid template identifier");
      }
    }
    return ids;
  }

  private ZoneId resolveTimeZone(ScheduleTemplate template) {
    String zone = template.getTimeZone();
    if (zone != null && !zone.isBlank()) {
      return ScheduleValidation.parseTimeZone(zone);
    }
    return defaultTimeZone.filter(value -> !value.isBlank()).map(ZoneId::of).orElseGet(ZoneId::systemDefault);
  }

  private List<ZonedDateTime> occurrences(ScheduleTemplate template, ZonedDateTime from, Duration horizon) {
    ZonedDateTime start = template.getStart();
    if (start == null || template.getEnd() == null) {
      throw invalid("Generation requires a template start and end");
    }
    limits.validateHorizon(horizon);
    start = start.withZoneSameInstant(resolveTimeZone(template));
    try {
      ZonedDateTime lower = from.withZoneSameInstant(start.getZone());
      ZonedDateTime until = lower.plus(horizon);
      String rule = template.getRecurrenceRule();
      if (rule == null || rule.isBlank()) {
        return !start.isBefore(lower) && start.isBefore(until) ? List.of(start) : List.of();
      }
      Recur<ZonedDateTime> recurrence = limits.recurrence(rule);
      // Include neighboring starts so a narrow window cannot hide a BY* interval violation.
      Duration margin = limits.minimumInterval();
      List<ZonedDateTime> candidates = recurrence
          .getDatesAsStream(start, lower.minus(margin), until.plus(margin), LIMIT + 3)
          .limit(LIMIT + 3)
          .toList();
      List<ZonedDateTime> dates = new ArrayList<>();
      ZonedDateTime previous = null;
      for (ZonedDateTime date : candidates) {
        if (previous != null) {
          limits.validateInterval(Duration.between(previous, date));
        }
        if (!date.isBefore(until)) {
          break;
        }
        if (!date.isBefore(lower)) {
          dates.add(date);
        }
        previous = date;
      }
      return dates;
    } catch (ServiceException ex) {
      throw ex;
    } catch (RuntimeException ex) {
      throw invalid("Invalid recurrence rule or generation horizon");
    }
  }

  protected Result<ScheduleEntry> generateEntries(ScheduleGenerationParams params) {
    Set<UUID> ids = identifiers(params);
    ZonedDateTime now = ZonedDateTime.now();
    ZonedDateTime from = params.getGenerateFrom() == null ? now : params.getGenerateFrom();
    if (from.isBefore(now)) {
      throw invalid("Generation cannot start in the past");
    }
    if (params.getEntryGenerateHorizon() != null) {
      limits.validateHorizon(params.getEntryGenerateHorizon());
    }
    List<ScheduleEntry> entries = new ArrayList<>();
    for (UUID id : ids) {
      require(Domains.Schedule.TEMPLATE, Actions.VIEW, id);
      ScheduleTemplate template = load(id);
      if (template == null) {
        throw new ServiceException(ErrorCode.not_found_error, "Schedule template not found");
      }
      if (template.getDeactivated() != null) {
        continue;
      }
      Duration horizon = params.getEntryGenerateHorizon();
      if (horizon == null) {
        horizon = template.getEntryGenerateHorizon();
      }
      List<ZonedDateTime> dates = occurrences(template, from, horizon == null ? defaultHorizon : horizon);
      if (entries.size() + dates.size() > LIMIT) {
        throw invalid("Too many occurrences in generation window");
      }
      for (ZonedDateTime date : dates) {
        entries.add(ScheduleEntryFactory.create(template, date));
      }
    }
    ScheduleValidation.validateIntervals(entries);
    List<ScheduleEntry> result = replace(ids, from, entries, params.isDryRun());
    return Result.success(result, result.size());
  }
}
