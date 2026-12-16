package com.dropchop.recyclone.base.jpa.model.schedule;

import com.dropchop.recyclone.base.api.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.jpa.model.attr.JpaAttribute;
import com.dropchop.recyclone.base.jpa.model.base.JpaUuid;
import com.dropchop.recyclone.base.jpa.model.localization.JpaTitleDescriptionTranslation;
import com.dropchop.recyclone.base.jpa.model.marker.HasJpaAttributes;
import com.dropchop.recyclone.base.jpa.model.tagging.JpaTag;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.ArrayList;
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
@Table(name = "schedule_entry")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "entry_type")
@DiscriminatorValue("item")
public class JpaScheduleItem extends JpaUuid
    implements ScheduleItem<JpaTag, JpaScheduleItem, JpaScheduleData, JpaTitleDescriptionTranslation>,
    HasJpaAttributes {

  @Column(name = "sequence_id")
  private String sequenceId;
  @Column(name = "starts_at")
  private ZonedDateTime start;
  @Column(name = "ends_at")
  private ZonedDateTime end;
  private String title;
  @Column(length = 8096)
  private String description;
  private String lang;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "parent_uuid")
  @OrderColumn(name = "item_idx")
  private List<JpaScheduleItem> items = new ArrayList<>();

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "entry_uuid")
  @OrderColumn(name = "data_idx")
  private List<JpaScheduleData> data = new ArrayList<>();

  @ElementCollection
  @CollectionTable(name = "schedule_entry_l", joinColumns = @JoinColumn(name = "entry_uuid"))
  private Set<JpaTitleDescriptionTranslation> translations;

  @ManyToMany
  @JoinTable(
      name = "schedule_entry_t",
      joinColumns = @JoinColumn(name = "entry_uuid"),
      inverseJoinColumns = @JoinColumn(name = "tag_uuid")
  )
  @OrderColumn(name = "idx")
  private List<JpaTag> tags;

  @ElementCollection
  @CollectionTable(name = "schedule_entry_a", joinColumns = @JoinColumn(name = "entry_uuid"))
  private Set<JpaAttribute<?>> jpaAttributes = new HashSet<>();

  private ZonedDateTime created;
  private ZonedDateTime modified;
  private ZonedDateTime deactivated;
}
