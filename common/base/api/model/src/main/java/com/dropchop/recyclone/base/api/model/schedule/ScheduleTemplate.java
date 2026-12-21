package com.dropchop.recyclone.base.api.model.schedule;

import com.dropchop.recyclone.base.api.model.localization.TitleDescriptionTranslation;
import com.dropchop.recyclone.base.api.model.tagging.Tag;

import java.time.Duration;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 02. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 02. 12. 2026
 */
public interface ScheduleTemplate<
  T extends Tag<T, TDT>,
  I extends ScheduleItem<T, I, ID, TDT>,
  ID extends ScheduleData<T, I, ID, TDT>,
  TDT extends TitleDescriptionTranslation> extends ScheduleItem<T, I, ID, TDT> {

  /**
   * RFC 5545 RRULE anchored at start. End closes the first occurrence and defines its elapsed duration.
   * Without a rule the template produces a single occurrence. The minimum recurrence interval
   * is configured by {@code recyclone.schedule.min-recurrence-interval} (default {@code PT5M}).
   */
  String getRecurrenceRule();

  void setRecurrenceRule(String recurrenceRule);

  /** Elapsed time to materialize from the generation boundary. */
  Duration getEntryGenerateHorizon();

  void setEntryGenerateHorizon(Duration entryGenerateHorizon);

  /** Recurrence zone ID. When absent, generation uses the configured zone or the JVM default. */
  String getTimeZone();

  void setTimeZone(String timeZone);
}
