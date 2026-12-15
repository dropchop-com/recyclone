package com.dropchop.recyclone.base.api.model.schedule;

import com.dropchop.recyclone.base.api.model.base.Model;
import com.dropchop.recyclone.base.api.model.localization.TitleDescriptionTranslation;
import com.dropchop.recyclone.base.api.model.marker.HasAttributes;
import com.dropchop.recyclone.base.api.model.marker.HasTags;
import com.dropchop.recyclone.base.api.model.marker.HasTitleDescriptionTranslation;
import com.dropchop.recyclone.base.api.model.marker.HasTranslationInlinedTitleDescription;
import com.dropchop.recyclone.base.api.model.marker.HasUuidV1;
import com.dropchop.recyclone.base.api.model.marker.state.HasCreated;
import com.dropchop.recyclone.base.api.model.marker.state.HasDeactivated;
import com.dropchop.recyclone.base.api.model.marker.state.HasModified;
import com.dropchop.recyclone.base.api.model.tagging.Tag;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 02. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 02. 12. 2026
 */
public interface ScheduleItem<
  T extends Tag<T, TDT>,
  I extends ScheduleItem<T, I, ID, TDT>,
  ID extends ScheduleData<T, I, ID, TDT>,
  TDT extends TitleDescriptionTranslation> extends Model, HasUuidV1, HasAttributes, HasCreated, HasModified,
    HasDeactivated, HasTags<T, TDT>, HasTitleDescriptionTranslation<TDT>, HasTranslationInlinedTitleDescription {

  /**
   * Identifier shared by entries created in the same sequence
   */
  String getSequenceId();

  void setSequenceId(String sequence);

  /**
   * Start of schedule entry
   */
  ZonedDateTime getStart();

  void setStart(ZonedDateTime start);

  /**
   * End of schedule entry
   */
  ZonedDateTime getEnd();

  void setEnd(ZonedDateTime end);

  /**
   * Searchable data attached to the entry
   */
  List<ID> getData();

  void setData(List<ID> data);

  /**
   * Nested schedule entries
   */
  List<I> getItems();

  void setItems(List<I> items);
}
