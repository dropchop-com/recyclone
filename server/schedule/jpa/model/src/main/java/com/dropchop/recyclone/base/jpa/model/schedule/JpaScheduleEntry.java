package com.dropchop.recyclone.base.jpa.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.jpa.model.localization.JpaTitleDescriptionTranslation;
import com.dropchop.recyclone.base.jpa.model.tagging.JpaTag;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@Setter
@Entity
@DiscriminatorValue("entry")
public class JpaScheduleEntry extends JpaScheduleItem
    implements ScheduleEntry<JpaTag, JpaScheduleItem, JpaScheduleTemplate, JpaScheduleData, JpaTitleDescriptionTranslation> {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "template_uuid")
  private JpaScheduleTemplate template;
}
