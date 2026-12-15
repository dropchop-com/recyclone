package com.dropchop.recyclone.base.es.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.es.model.localization.EsTitleDescriptionTranslation;
import com.dropchop.recyclone.base.es.model.tagging.EsTag;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@Setter
public class EsScheduleEntry extends EsScheduleItem
    implements ScheduleEntry<EsTag, EsScheduleItem, EsScheduleTemplate, EsScheduleData, EsTitleDescriptionTranslation> {

  private EsScheduleTemplate template;
}
