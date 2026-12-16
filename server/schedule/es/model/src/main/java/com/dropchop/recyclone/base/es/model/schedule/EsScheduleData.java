package com.dropchop.recyclone.base.es.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleData;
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
public class EsScheduleData extends EsUuid
    implements ScheduleData<EsTag, EsScheduleItem, EsScheduleData, EsTitleDescriptionTranslation>,
    HasEsAttributes {

  private String dataType;
  private String dataId;
  private String name;

  private List<EsTag> tags;

  private Set<EsAttribute<?>> esAttributes = new HashSet<>();

  private ZonedDateTime created;
  private ZonedDateTime modified;
  private ZonedDateTime deactivated;
}
