package com.dropchop.recyclone.base.dto.model.invoke;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@SuperBuilder
@RequiredArgsConstructor
public class ScheduleQueryParams extends QueryParams {

  @Override
  @JsonIgnore
  public List<String> getAvailableFields() {
    return List.of(
        "uuid", "sequenceId", "title", "description", "lang",
        "start", "end", "created", "modified", "deactivated"
    );
  }
}
