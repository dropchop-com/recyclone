package com.dropchop.recyclone.schedule.jaxrs.internal;

import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.utils.Uuid;
import com.dropchop.recyclone.base.api.rest.ClassicRestByIdResource;
import com.dropchop.recyclone.base.api.service.CrudService;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleQueryParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import jakarta.inject.Inject;

import java.util.List;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.query.Condition.and;
import static com.dropchop.recyclone.base.api.model.query.Condition.field;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
abstract class ScheduleResource<T extends ScheduleItem> extends ClassicRestByIdResource<T, ScheduleQueryParams> {

  @Inject
  ScheduleQueryParams params;

  abstract CrudService<T> getService();

  private void validate(List<T> entries, boolean create) {
    if (entries == null || entries.isEmpty()) {
      throw new ServiceException(ErrorCode.data_validation_error, "Schedule entries are required");
    }
    for (T entry : entries) {
      if (entry == null || (!create && entry.getUuid() == null)) {
        throw new ServiceException(ErrorCode.data_validation_error, "A schedule entry ID is required");
      }
      if (entry.getUuid() == null) {
        entry.setUuid(Uuid.getTimeBased());
      }
    }
  }

  @Override
  public Result<T> get() {
    return getService().search();
  }

  @Override
  public Result<T> getById(UUID id) {
    params.setCondition(and(field("uuid", id.toString())));
    return getService().search();
  }

  @Override
  public Result<T> search(ScheduleQueryParams parameters) {
    return getService().search();
  }

  @Override
  public Result<T> create(List<T> entries) {
    validate(entries, true);
    return getService().create(entries);
  }

  @Override
  public Result<T> update(List<T> entries) {
    validate(entries, false);
    return getService().update(entries);
  }

  @Override
  public Result<T> delete(List<T> entries) {
    validate(entries, false);
    return getService().delete(entries);
  }
}
