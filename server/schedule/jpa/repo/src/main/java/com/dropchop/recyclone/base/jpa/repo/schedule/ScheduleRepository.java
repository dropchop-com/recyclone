package com.dropchop.recyclone.base.jpa.repo.schedule;

import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleItem;
import com.dropchop.recyclone.base.jpa.repo.BlazeCriteriaDecorator;
import com.dropchop.recyclone.base.jpa.repo.BlazeRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
abstract class ScheduleRepository<E extends JpaScheduleItem> extends BlazeRepository<E, UUID> {

  @Override
  protected <S extends E> Collection<BlazeCriteriaDecorator<S>> getCommonCriteriaDecorators() {
    Collection<BlazeCriteriaDecorator<S>> decorators = new ArrayList<>(super.getCommonCriteriaDecorators());
    decorators.add(new ScheduleCriteriaDecorator<>());
    return decorators;
  }

  @Override
  public <X extends UUID> int deleteById(Collection<X> ids) {
    // Entity removal also clears owned children and join tables.
    return ids.isEmpty() ? 0 : delete(findById(ids)).size();
  }
}
