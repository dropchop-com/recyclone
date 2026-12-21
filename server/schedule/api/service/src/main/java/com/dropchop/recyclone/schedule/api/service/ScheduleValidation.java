package com.dropchop.recyclone.schedule.api.service;

import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleTemplate;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Collection;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
public final class ScheduleValidation {

  private ScheduleValidation() {
  }

  static ZoneId parseTimeZone(String timeZone) {
    try {
      return ZoneId.of(timeZone);
    } catch (DateTimeException ex) {
      throw new ServiceException(ErrorCode.data_validation_error, "Invalid schedule time zone");
    }
  }

  public static void validateIntervals(Collection<? extends ScheduleItem<?, ?, ?, ?>> items) {
    for (ScheduleItem<?, ?, ?, ?> item : items) {
      if (item == null) {
        throw new ServiceException(ErrorCode.data_validation_error, "Missing schedule child");
      }
      if (item instanceof ScheduleTemplate<?, ?, ?, ?> template) {
        if (template.getEntryGenerateHorizon() != null && !template.getEntryGenerateHorizon().isPositive()) {
          throw new ServiceException(ErrorCode.data_validation_error, "Generation horizon must be positive");
        }
        if (template.getTimeZone() != null && !template.getTimeZone().isBlank()) {
          parseTimeZone(template.getTimeZone());
        }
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
