package com.dropchop.recyclone.base.jpa.mapper.schedule;

import com.dropchop.recyclone.base.api.mapper.MappingContext;
import com.dropchop.recyclone.base.api.mapper.ToEntityMapper;
import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.marker.HasUuid;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleData;
import com.dropchop.recyclone.base.jpa.model.schedule.JpaScheduleItem;
import org.mapstruct.AfterMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
interface ScheduleItemToJpaMapper<D extends ScheduleItem, E extends JpaScheduleItem>
    extends ToEntityMapper<D, E> {

  @Mapping(target = "getFirstTagByType", ignore = true)
  @Mapping(target = "jpaAttributes", ignore = true)
  @Mapping(target = "items", ignore = true)
  @Mapping(target = "data", ignore = true)
  void updateItem(ScheduleItem source, @MappingTarget JpaScheduleItem target, @Context MappingContext context);

  @Mapping(target = "getFirstTagByType", ignore = true)
  @Mapping(target = "jpaAttributes", ignore = true)
  void updateData(ScheduleData source, @MappingTarget JpaScheduleData target, @Context MappingContext context);

  // Keep the managed collection and reuse only children already owned by this entry.
  private static <S extends HasUuid, T extends HasUuid> void replaceChildren(
      List<S> source,
      List<T> target,
      Supplier<T> factory,
      BiConsumer<S, T> update
  ) {
    Map<UUID, T> existing = new HashMap<>();
    for (T child : target) {
      existing.put(child.getUuid(), child);
    }
    target.clear();
    for (S dto : source) {
      if (dto == null) {
        throw new ServiceException(ErrorCode.data_validation_error, "Missing schedule child");
      }
      T child = existing.remove(dto.getUuid());
      if (child == null) {
        child = factory.get();
      }
      update.accept(dto, child);
      target.add(child);
    }
  }

  @AfterMapping
  default void mapChildren(ScheduleItem source, @MappingTarget JpaScheduleItem target, @Context MappingContext context) {
    if (source.getData() != null) {
      replaceChildren(
          source.getData(), target.getData(), JpaScheduleData::new,
          (dto, entity) -> updateData(dto, entity, context)
      );
    }
    if (source.getItems() != null) {
      replaceChildren(
          source.getItems(), target.getItems(), JpaScheduleItem::new,
          (dto, entity) -> updateItem(dto, entity, context)
      );
    }
  }
}
