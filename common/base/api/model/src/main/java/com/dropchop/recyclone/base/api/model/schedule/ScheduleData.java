package com.dropchop.recyclone.base.api.model.schedule;

import com.dropchop.recyclone.base.api.model.base.Model;
import com.dropchop.recyclone.base.api.model.localization.TitleDescriptionTranslation;
import com.dropchop.recyclone.base.api.model.marker.HasAttributes;
import com.dropchop.recyclone.base.api.model.marker.HasTags;
import com.dropchop.recyclone.base.api.model.marker.HasUuid;
import com.dropchop.recyclone.base.api.model.marker.state.HasCreated;
import com.dropchop.recyclone.base.api.model.marker.state.HasDeactivated;
import com.dropchop.recyclone.base.api.model.marker.state.HasModified;
import com.dropchop.recyclone.base.api.model.tagging.Tag;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 02. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 02. 12. 2026
 */
public interface ScheduleData<
  T extends Tag<T, TDT>,
  I extends ScheduleItem<T, I, ID, TDT>,
  ID extends ScheduleData<T, I, ID, TDT>,
  TDT extends TitleDescriptionTranslation> extends Model, HasUuid, HasCreated, HasModified, HasDeactivated,
    HasAttributes, HasTags<T, TDT> {

  String getDataType();

  void setDataType(String dataType);

  String getDataId();

  void setDataId(String dataId);

  String getName();

  void setName(String name);
}
