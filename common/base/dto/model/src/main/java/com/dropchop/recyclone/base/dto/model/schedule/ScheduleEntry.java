package com.dropchop.recyclone.base.dto.model.schedule;

import com.dropchop.recyclone.base.dto.model.localization.TitleDescriptionTranslation;
import com.dropchop.recyclone.base.dto.model.tagging.Tag;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 02. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 02. 12. 2026
 */
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@JsonInclude(NON_NULL)
@JsonTypeInfo(
  use = JsonTypeInfo.Id.NAME,
  defaultImpl = ScheduleEntry.class,
  include = JsonTypeInfo.As.EXISTING_PROPERTY,
  property = "type"
)
public class ScheduleEntry extends ScheduleItem
  implements com.dropchop.recyclone.base.api.model.schedule.ScheduleEntry<
    Tag, ScheduleItem, ScheduleTemplate, ScheduleData, TitleDescriptionTranslation> {

  private ScheduleTemplate template;
}
