package com.dropchop.recyclone.quarkus.runtime.rest.jaxrs;

import com.dropchop.recyclone.base.api.model.marker.state.HasModified;
import com.dropchop.recyclone.base.api.model.rest.Result;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.EntityTag;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.function.Supplier;

import static jakarta.ws.rs.core.HttpHeaders.ETAG;

public class EntityTagResponseFilter implements ContainerResponseFilter {

  private final Supplier<EntityTag> entityTag;

  public EntityTagResponseFilter(Supplier<EntityTag> entityTag) {
    this.entityTag = entityTag;
  }

  private static boolean canWriteEntityTag(ContainerResponseContext response) {
    int status = response.getStatus();
    return status >= 200 && status < 300 && !response.getHeaders().containsKey(ETAG);
  }

  private static EntityTag modifiedEntityTag(Object entity) {
    boolean dropchop = entity instanceof Result<?, ?, ?>;
    if (entity instanceof Result<?, ?, ?> result) {
      entity = result.getData();
    }
    if (entity instanceof List<?> items) {
      entity = items.size() == 1 ? items.getFirst() : null;
    }
    if (entity instanceof HasModified item) {
      ZonedDateTime modified = item.getModified();
      return modified == null ? null : OptimisticConcurrency.modifiedEntityTag(modified, dropchop);
    }
    return null;
  }

  public static void writeEntityTag(ContainerResponseContext response, EntityTag entityTag) {
    if (entityTag != null && canWriteEntityTag(response)) {
      response.getHeaders().putSingle(ETAG, entityTag);
    }
  }

  @Override
  public void filter(ContainerRequestContext request, ContainerResponseContext response) {
    if (!canWriteEntityTag(response)) {
      return;
    }
    EntityTag tag = entityTag.get();
    if (tag == null) {
      tag = modifiedEntityTag(response.getEntity());
    }
    writeEntityTag(response, tag);
  }
}
