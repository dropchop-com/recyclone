package com.dropchop.recyclone.base.jpa.repo.schedule;

import com.blazebit.persistence.RestrictionBuilder;
import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.query.Condition;
import com.dropchop.recyclone.base.api.model.query.Field;
import com.dropchop.recyclone.base.api.model.query.condition.And;
import com.dropchop.recyclone.base.api.model.query.operator.Eq;
import com.dropchop.recyclone.base.api.model.query.operator.Gt;
import com.dropchop.recyclone.base.api.model.query.operator.Gte;
import com.dropchop.recyclone.base.api.model.query.operator.In;
import com.dropchop.recyclone.base.api.model.query.operator.Lt;
import com.dropchop.recyclone.base.api.model.query.operator.Lte;
import com.dropchop.recyclone.base.dto.model.invoke.QueryParams;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleEntry;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleTemplate;
import com.dropchop.recyclone.base.jpa.repo.BlazeCriteriaDecorator;

import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Set;
import java.util.UUID;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
class ScheduleCriteriaDecorator<E> extends BlazeCriteriaDecorator<E> {

  private static final Set<String> DATES = Set.of("start", "end", "created", "modified", "deactivated");
  private static final Set<String> FIELDS = Set.of("uuid", "sequenceId", "title", "description", "lang");

  private ServiceException invalidQuery() {
    return new ServiceException(ErrorCode.parameter_validation_error, "Unsupported JPA schedule search criteria");
  }

  private Object value(String name, Object input) {
    if (input instanceof ZonedDateTime && DATES.contains(name)) {
      return input;
    }
    if (!(input instanceof String text)) {
      throw invalidQuery();
    }
    try {
      if (name.equals("uuid") || name.equals("template.uuid")) {
        return UUID.fromString(text);
      }
      return DATES.contains(name) ? ZonedDateTime.parse(text) : text;
    } catch (IllegalArgumentException | DateTimeParseException e) {
      throw invalidQuery();
    }
  }

  private boolean supports(String name) {
    Class<?> root = getContext().getRootClass();
    return FIELDS.contains(name) || DATES.contains(name)
        || (name.equals("template.uuid") && root == JpaScheduleEntry.class)
        || (name.equals("recurrenceRule") && root == JpaScheduleTemplate.class);
  }

  private void apply(Condition condition) {
    if (condition instanceof And and) {
      and.get$and().forEach(this::apply);
      return;
    }
    if (!(condition instanceof Field<?> field) || field.size() != 1) {
      throw invalidQuery();
    }
    String name = field.getName();
    if (name == null || !supports(name) || field.get(name) == null) {
      throw invalidQuery();
    }
    RestrictionBuilder<?> where = getContext().getCriteriaBuilder().where(getContext().getRootAlias() + "." + name);
    switch (field.get(name)) {
      case Eq<?> eq -> where.eq(value(name, eq.get$eq()));
      case Gt<?> gt -> where.gt(value(name, gt.get$gt()));
      case Gte<?> gte -> where.ge(value(name, gte.get$gte()));
      case Lt<?> lt -> where.lt(value(name, lt.get$lt()));
      case Lte<?> lte -> where.le(value(name, lte.get$lte()));
      case In<?> in -> where.in(in.get$in().stream().map(item -> value(name, item)).toList());
      case String text -> where.eq(value(name, text));
      case ZonedDateTime date -> where.eq(value(name, date));
      default -> throw invalidQuery();
    }
  }

  @Override
  public void decorate() {
    if (!(getContext().getParams() instanceof QueryParams params)) {
      return;
    }
    if (params.getAggregate() != null && !params.getAggregate().isEmpty()) {
      throw invalidQuery();
    }
    if (params.getCondition() != null) {
      apply(params.getCondition());
    }
  }
}
