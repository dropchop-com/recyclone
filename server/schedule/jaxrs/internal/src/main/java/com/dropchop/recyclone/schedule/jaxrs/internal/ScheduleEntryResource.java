package com.dropchop.recyclone.schedule.jaxrs.internal;

import com.dropchop.recyclone.base.dto.model.invoke.ScheduleGenerationParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.schedule.api.service.ScheduleEntryService;
import com.dropchop.recyclone.schedule.api.service.ScheduleGenerationService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import lombok.Getter;

import java.util.List;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@RequestScoped
public class ScheduleEntryResource extends ScheduleResource<ScheduleEntry>
    implements com.dropchop.recyclone.schedule.api.jaxrs.internal.ScheduleEntryResource {

  @Inject
  @SuppressWarnings("CdiInjectionPointsInspection")
  ScheduleEntryService service;

  @Inject
  ScheduleGenerationService generationService;

  @Override
  public Result<ScheduleEntry> generate(ScheduleGenerationParams params) {
    return generationService.generate(params);
  }

  @Override
  public List<ScheduleEntry> generateRest(ScheduleGenerationParams params) {
    return unwrap(generate(params));
  }
}
