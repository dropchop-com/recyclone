package com.dropchop.recyclone.schedule.api.service;

import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.schedule.ScheduleTemplate;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.fortuna.ical4j.model.Recur;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.time.ZonedDateTime;

/**
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 12. 2026
 */
@ApplicationScoped
public class ScheduleGenerationLimits {

  @Inject
  @ConfigProperty(name = "recyclone.schedule.min-recurrence-interval", defaultValue = "PT5M")
  Duration minimumInterval;

  @Inject
  @ConfigProperty(name = "recyclone.schedule.max-entry-generate-horizon", defaultValue = "P31D")
  Duration maximumHorizon;

  @PostConstruct
  void validateConfiguration() {
    if (!minimumInterval.isPositive() || !maximumHorizon.isPositive()) {
      throw new IllegalStateException("Schedule recurrence and horizon limits must be positive");
    }
  }

  void validateHorizon(Duration horizon) {
    if (!horizon.isPositive() || horizon.compareTo(maximumHorizon) > 0) {
      throw new ServiceException(
          ErrorCode.data_validation_error, "Generation horizon must be positive and at most " + maximumHorizon
      );
    }
  }

  Duration minimumInterval() {
    return minimumInterval;
  }

  void validateInterval(Duration interval) {
    if (interval.compareTo(minimumInterval) < 0) {
      throw new ServiceException(
          ErrorCode.data_validation_error, "Recurrence interval must be at least " + minimumInterval
      );
    }
  }

  Recur<ZonedDateTime> recurrence(String rule) {
    Recur<ZonedDateTime> recurrence;
    try {
      recurrence = new Recur<>(rule);
    } catch (RuntimeException ex) {
      throw new ServiceException(ErrorCode.data_validation_error, "Invalid recurrence rule");
    }
    if (recurrence.getCount() == 0 || recurrence.getInterval() == 0 || recurrence.getFrequency() == null) {
      throw new ServiceException(ErrorCode.data_validation_error, "Invalid recurrence frequency, count or interval");
    }
    // Bound the expansion step before evaluating filters. Calendar units vary in elapsed length.
    int interval = Math.max(1, recurrence.getInterval());
    switch (recurrence.getFrequency()) {
      case SECONDLY -> validateInterval(Duration.ofSeconds(interval));
      case MINUTELY -> validateInterval(Duration.ofMinutes(interval));
      case HOURLY -> validateInterval(Duration.ofHours(interval));
      default -> {
        // Check calendar rules and BY* expansions against the actual occurrence instants.
      }
    }
    return recurrence;
  }

  public void validateTemplate(ScheduleTemplate<?, ?, ?, ?> template) {
    if (template.getEntryGenerateHorizon() != null) {
      validateHorizon(template.getEntryGenerateHorizon());
    }
    String rule = template.getRecurrenceRule();
    if (rule != null && !rule.isBlank()) {
      recurrence(rule);
    }
  }
}
