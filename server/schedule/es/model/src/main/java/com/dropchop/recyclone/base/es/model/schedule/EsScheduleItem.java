package com.dropchop.recyclone.base.es.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.es.model.attr.EsAttribute;
import com.dropchop.recyclone.base.es.model.base.EsUuid;
import com.dropchop.recyclone.base.es.model.localization.EsTitleDescriptionTranslation;
import com.dropchop.recyclone.base.es.model.marker.HasEsAttributes;
import com.dropchop.recyclone.base.es.model.tagging.EsTag;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@Setter
public class EsScheduleItem extends EsUuid
    implements ScheduleItem<EsTag, EsScheduleItem, EsScheduleData, EsTitleDescriptionTranslation>,
    HasEsAttributes {

  private String sequenceId;
  private ZonedDateTime start;
  private ZonedDateTime end;
  private String title;
  private String description;
  private String lang;

  private List<EsScheduleItem> items;

  private List<EsScheduleData> data;

  private Set<EsTitleDescriptionTranslation> translations;

  private List<EsTag> tags;

  private Set<EsAttribute<?>> esAttributes = new HashSet<>();

  private ZonedDateTime created;
  private ZonedDateTime modified;
  private ZonedDateTime deactivated;
}
