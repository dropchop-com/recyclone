package com.dropchop.recyclone.schedule.api.service;

import com.dropchop.recyclone.base.api.model.security.Constants.Domains;
import com.dropchop.recyclone.base.api.service.CrudService;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
public interface ScheduleTemplateService extends CrudService<ScheduleTemplate> {

  @Override
  default String getSecurityDomain() {
    return Domains.Schedule.TEMPLATE;
  }
}
