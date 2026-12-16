package com.dropchop.recyclone.base.api.model.schedule;

import com.dropchop.recyclone.base.api.model.localization.TitleDescriptionTranslation;
import com.dropchop.recyclone.base.api.model.tagging.Tag;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 02. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 02. 12. 2026
 */
public interface ScheduleEntry<
  T extends Tag<T, TDT>,
  I extends ScheduleItem<T, I, ID, TDT>,
  IT extends ScheduleTemplate<T, I, ID, TDT>,
  ID extends ScheduleData<T, I, ID, TDT>,
  TDT extends TitleDescriptionTranslation> extends ScheduleItem<T, I, ID, TDT> {

  /**
   * Template for this entry
   */
  IT getTemplate();

  void setTemplate(IT template);
}
