package com.dropchop.recyclone.base.dto.model.schedule;

import com.dropchop.recyclone.base.api.model.attr.Attribute;
import com.dropchop.recyclone.base.dto.model.base.DtoId;
import com.dropchop.recyclone.base.dto.model.localization.TitleDescriptionTranslation;
import com.dropchop.recyclone.base.dto.model.tagging.Tag;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Singular;
import lombok.ToString;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_EMPTY;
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
@JsonSubTypes({
    @JsonSubTypes.Type(ScheduleItem.class),
    @JsonSubTypes.Type(ScheduleEntry.class),
    @JsonSubTypes.Type(ScheduleTemplate.class)
})
@JsonTypeInfo(
  use = JsonTypeInfo.Id.NAME,
  include = JsonTypeInfo.As.EXISTING_PROPERTY,
  property = "type"
)
public class ScheduleItem extends DtoId
  implements com.dropchop.recyclone.base.api.model.schedule.ScheduleItem<
    Tag, ScheduleItem, ScheduleData, TitleDescriptionTranslation> {

  private final String type = this.getClass().getSimpleName();

  private String sequenceId;

  private ZonedDateTime start;

  private ZonedDateTime end;

  private String title;

  private String description;

  private String lang;

  @Singular
  @JsonInclude(NON_EMPTY)
  private List<ScheduleItem> items;

  @Singular
  @JsonInclude(NON_EMPTY)
  private List<ScheduleData> data;

  @Singular
  @JsonInclude(NON_EMPTY)
  private Set<TitleDescriptionTranslation> translations;

  @JsonInclude(NON_EMPTY)
  private List<Tag> tags;

  @JsonInclude(NON_EMPTY)
  private Set<Attribute<?>> attributes;

  private ZonedDateTime created;
  private ZonedDateTime modified;
  private ZonedDateTime deactivated;
}
