package com.dropchop.recyclone.base.es.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.es.model.localization.EsTitleDescriptionTranslation;
import com.dropchop.recyclone.base.es.model.tagging.EsTag;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@Setter
public class EsScheduleTemplate extends EsScheduleItem
    implements ScheduleTemplate<EsTag, EsScheduleItem, EsScheduleData, EsTitleDescriptionTranslation> {

  private String recurrenceRule;

  @JsonFormat(shape = JsonFormat.Shape.STRING)
  private Duration entryGenerateHorizon;

  private String timeZone;
}
