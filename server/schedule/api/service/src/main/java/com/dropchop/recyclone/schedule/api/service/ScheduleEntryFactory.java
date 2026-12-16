package com.dropchop.recyclone.schedule.api.service;

import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;

/**
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 12. 2026
 */
final class ScheduleEntryFactory {

  private ScheduleEntryFactory() {
  }

  private static ScheduleData copyData(ScheduleData source) {
    ScheduleData data = new ScheduleData();
    data.setDataType(source.getDataType());
    data.setDataId(source.getDataId());
    data.setName(source.getName());
    data.setTags(source.getTags());
    data.setAttributes(source.getAttributes());
    data.setDeactivated(source.getDeactivated());
    return data;
  }

  private static void copy(ScheduleItem source, ScheduleItem target, Duration shift) {
    target.setTitle(source.getTitle());
    target.setDescription(source.getDescription());
    target.setLang(source.getLang());
    target.setSequenceId(source.getSequenceId());
    target.setTags(source.getTags());
    target.setTranslations(source.getTranslations());
    target.setAttributes(source.getAttributes());
    target.setDeactivated(source.getDeactivated());
    if (source.getStart() != null) {
      target.setStart(source.getStart().plus(shift));
    }
    if (source.getEnd() != null) {
      target.setEnd(source.getEnd().plus(shift));
    }
    if (source.getItems() != null) {
      target.setItems(new ArrayList<>());
      for (ScheduleItem child : source.getItems()) {
        ScheduleItem item = new ScheduleItem();
        copy(child, item, shift);
        target.getItems().add(item);
      }
    }
    if (source.getData() != null) {
      target.setData(source.getData().stream().map(ScheduleEntryFactory::copyData).toList());
    }
  }

  static ScheduleEntry create(ScheduleTemplate template, ZonedDateTime start) {
    ScheduleEntry entry = new ScheduleEntry();
    copy(template, entry, Duration.between(template.getStart(), start));
    ScheduleTemplate reference = new ScheduleTemplate();
    reference.setUuid(template.getUuid());
    entry.setTemplate(reference);
    if (entry.getSequenceId() == null) {
      entry.setSequenceId(template.getUuid().toString());
    }
    return entry;
  }
}
