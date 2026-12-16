package com.dropchop.recyclone.base.jpa.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.jpa.model.attr.JpaAttribute;
import com.dropchop.recyclone.base.jpa.model.base.JpaUuid;
import com.dropchop.recyclone.base.jpa.model.localization.JpaTitleDescriptionTranslation;
import com.dropchop.recyclone.base.jpa.model.marker.HasJpaAttributes;
import com.dropchop.recyclone.base.jpa.model.tagging.JpaTag;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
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
@Entity
@Table(name = "schedule_data")
public class JpaScheduleData extends JpaUuid
    implements ScheduleData<JpaTag, JpaScheduleItem, JpaScheduleData, JpaTitleDescriptionTranslation>,
    HasJpaAttributes {

  @Column(name = "data_type")
  private String dataType;
  @Column(name = "data_id")
  private String dataId;
  private String name;

  @ManyToMany
  @JoinTable(
      name = "schedule_data_t",
      joinColumns = @JoinColumn(name = "data_uuid"),
      inverseJoinColumns = @JoinColumn(name = "tag_uuid")
  )
  @OrderColumn(name = "idx")
  private List<JpaTag> tags;

  @ElementCollection
  @CollectionTable(name = "schedule_data_a", joinColumns = @JoinColumn(name = "data_uuid"))
  private Set<JpaAttribute<?>> jpaAttributes = new HashSet<>();

  private ZonedDateTime created;
  private ZonedDateTime modified;
  private ZonedDateTime deactivated;
}
