package com.dropchop.recyclone.base.api.mapper;

import com.dropchop.recyclone.base.api.model.base.Entity;
import com.dropchop.recyclone.base.api.model.base.Model;
import com.dropchop.recyclone.base.api.model.marker.HasUuid;
import com.dropchop.recyclone.base.api.model.marker.HasUuidV1;
import com.dropchop.recyclone.base.api.model.security.Constants.Actions;
import com.dropchop.recyclone.base.api.model.utils.Uuid;

import java.util.List;
import java.util.UUID;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
public final class SetEntityUuid implements AfterToEntityListener {

  private final List<Class<?>> types;

  public SetEntityUuid(Class<?>... types) {
    this.types = List.of(types);
  }

  @Override
  public void after(Model model, Entity entity, MappingContext context) {
    if (!Actions.CREATE.equals(context.getSecurityAction()) && !Actions.UPDATE.equals(context.getSecurityAction())) {
      return;
    }
    if (entity instanceof HasUuid identified && identified.getUuid() == null && types.stream().anyMatch(t -> t.isInstance(entity))) {
      identified.setUuid(entity instanceof HasUuidV1 ? Uuid.getTimeBased() : UUID.randomUUID());
    }
  }
}
