package com.dropchop.recyclone.base.jpa.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.jpa.model.localization.JpaTitleDescriptionTranslation;
import com.dropchop.recyclone.base.jpa.model.tagging.JpaTag;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@Setter
@Entity
@DiscriminatorValue("template")
public class JpaScheduleTemplate extends JpaScheduleItem
    implements ScheduleTemplate<JpaTag, JpaScheduleItem, JpaScheduleData, JpaTitleDescriptionTranslation> {

  @Column(name = "recurrence_rule", length = 2048)
  private String recurrenceRule;

  @Column(name = "entry_generate_horizon")
  private Duration entryGenerateHorizon;

  @Column(name = "time_zone")
  private String timeZone;
}
