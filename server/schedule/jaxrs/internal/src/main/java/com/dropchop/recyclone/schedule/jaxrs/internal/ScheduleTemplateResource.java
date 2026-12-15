package com.dropchop.recyclone.schedule.jaxrs.internal;

import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.schedule.api.service.ScheduleTemplateService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import lombok.Getter;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
@RequestScoped
public class ScheduleTemplateResource extends ScheduleResource<ScheduleTemplate>
    implements com.dropchop.recyclone.schedule.api.jaxrs.internal.ScheduleTemplateResource {

  @Inject
  @SuppressWarnings("CdiInjectionPointsInspection")
  ScheduleTemplateService service;
}
