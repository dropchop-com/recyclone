package com.dropchop.recyclone.schedule.es.service;

import com.dropchop.recyclone.base.api.model.security.Constants.Actions;
import com.dropchop.recyclone.base.api.service.ElasticCrudServiceImpl;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleItem;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleRepository;
import com.dropchop.recyclone.schedule.api.service.ScheduleValidation;

import java.util.Collection;
import java.util.UUID;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
abstract class ElasticScheduleService<D extends ScheduleItem, E extends EsScheduleItem>
    extends ElasticCrudServiceImpl<D, E, UUID> {

  @Override
  public abstract EsScheduleRepository<E> getRepository();

  @Override
  protected void save(Collection<E> entries) {
    ScheduleValidation.validateIntervals(entries);
    if (Actions.CREATE.equals(getExecutionContext().getSecurityAction())) {
      getRepository().create(entries);
    } else {
      super.save(entries);
    }
  }
}
