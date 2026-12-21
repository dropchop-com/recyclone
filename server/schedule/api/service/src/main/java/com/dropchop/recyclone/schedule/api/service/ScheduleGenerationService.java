package com.dropchop.recyclone.schedule.api.service;

import com.dropchop.recyclone.base.api.model.security.Constants.Domains;
import com.dropchop.recyclone.base.api.service.Service;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleGenerationParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;

/**
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 12. 2026
 */
public interface ScheduleGenerationService extends Service {

  @Override
  default String getSecurityDomain() {
    return Domains.Schedule.ENTRY;
  }

  /** Replace all occurrences starting at or after the boundary, including those beyond the new horizon. */
  Result<ScheduleEntry> generate(ScheduleGenerationParams params);
}
