package com.dropchop.recyclone.base.api.model.schedule.tag;

import com.dropchop.recyclone.base.api.model.localization.TitleTranslation;
import com.dropchop.recyclone.base.api.model.tagging.NamedTag;
import com.dropchop.recyclone.base.api.model.tagging.Tag;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 02. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 02. 12. 2026
 */
public interface ScheduleGroup<T extends Tag<T, TT>, TT extends TitleTranslation> extends NamedTag<T, TT> {
}
