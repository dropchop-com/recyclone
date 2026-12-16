package com.dropchop.recyclone.base.dto.model.invoke;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.ZonedDateTime;

/**
 * Selects templates by UUID. The inherited {@code identifiers} list is required.
 * Generation rejects a missing or empty list.
 *
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 12. 2026
 */
@Getter
@Setter
public class ScheduleGenerationParams extends IdentifierParams {

  /** Inclusive replacement boundary. Defaults to the current time when generation begins. */
  private ZonedDateTime generateFrom;

  /**
   * Duration to generate from {@code generateFrom}. If omitted, each template supplies its own
   * horizon. Templates without a horizon use {@code recyclone.schedule.entry-generate-horizon},
   * which defaults to seven days ({@code P7D}). All horizons must be positive and at most
   * {@code recyclone.schedule.max-entry-generate-horizon} (default {@code P31D}).
   */
  @JsonFormat(shape = JsonFormat.Shape.STRING)
  private Duration entryGenerateHorizon;

  /**
   * Defaults to {@code false}, replacing all selected templates' entries starting at or after
   * {@code generateFrom}, including those beyond the new horizon. Set to {@code true} to
   * preview entries without saving or deleting anything.
   */
  private boolean dryRun;
}
