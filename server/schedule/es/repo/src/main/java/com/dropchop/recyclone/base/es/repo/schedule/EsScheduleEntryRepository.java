package com.dropchop.recyclone.base.es.repo.schedule;

import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.dto.model.invoke.QueryParams;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleEntry;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.query.Condition.and;
import static com.dropchop.recyclone.base.api.model.query.Condition.field;
import static com.dropchop.recyclone.base.api.model.query.ConditionOperator.gte;
import static com.dropchop.recyclone.base.api.model.query.ConditionOperator.in;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@ApplicationScoped
public class EsScheduleEntryRepository extends EsScheduleRepository<EsScheduleEntry> {

  private final Class<EsScheduleEntry> rootClass = EsScheduleEntry.class;

  public List<EsScheduleEntry> future(Set<UUID> ids, ZonedDateTime from) {
    QueryParams params = new QueryParams();
    params.condition(and(
        field("template.uuid", in(ids.stream().map(UUID::toString).toList())),
        field("start", gte(from.toInstant().toString()))
    ));
    params.tryGetResultFilter().setSize(10000);
    MappingContext context = new MappingContext();
    context.setParams(params);
    List<EsScheduleEntry> entries = find(getRepositoryExecContext(context));
    if (context.getTotalCount() > entries.size() || entries.size() >= 10000) {
      throw new ServiceException(ErrorCode.data_validation_error, "Too many existing entries for replacement");
    }
    // Elasticsearch date queries use millisecond precision. Check the original timestamps before deleting.
    return entries.stream()
        .filter(e -> e.getTemplate() != null && ids.contains(e.getTemplate().getUuid()))
        .filter(e -> e.getStart() != null && !e.getStart().isBefore(from))
        .toList();
  }
}
