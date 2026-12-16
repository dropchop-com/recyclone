package com.dropchop.recyclone.schedule.api.service;

import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleItem;

import java.util.Collection;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
public final class ScheduleValidation {

  private ScheduleValidation() {
  }

  public static void validateIntervals(Collection<? extends ScheduleItem<?, ?, ?, ?>> items) {
    for (ScheduleItem<?, ?, ?, ?> item : items) {
      if (item == null) {
        throw new ServiceException(ErrorCode.data_validation_error, "Missing schedule child");
      }
      if (item.getStart() != null && item.getEnd() != null && !item.getEnd().isAfter(item.getStart())) {
        throw new ServiceException(ErrorCode.data_validation_error, "Schedule end must follow start");
      }
      if (item.getItems() != null) {
        validateIntervals(item.getItems());
      }
    }
  }
}
