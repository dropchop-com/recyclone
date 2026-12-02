package com.dropchop.recyclone.quarkus.runtime.rest.jaxrs;

import com.dropchop.recyclone.base.dto.model.base.Generic;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.EntityTag;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.ZonedDateTime;
import java.util.List;

import static jakarta.ws.rs.core.HttpHeaders.ACCEPT;
import static jakarta.ws.rs.core.HttpHeaders.ETAG;
import static jakarta.ws.rs.core.HttpHeaders.VARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResponseHeadersTest {

  private static final ZonedDateTime MODIFIED = ZonedDateTime.parse("2026-12-02T18:00:00+01:00");

  private static ContainerResponseContext response(
      int status,
      Object entity,
      MultivaluedMap<String, Object> headers
  ) {
    return (ContainerResponseContext) Proxy.newProxyInstance(
        ContainerResponseContext.class.getClassLoader(),
        new Class<?>[]{ContainerResponseContext.class},
        (proxy, method, args) -> switch (method.getName()) {
          case "getEntity" -> entity;
          case "getStatus" -> status;
          case "getHeaders" -> headers;
          case "getHeaderString" -> {
            @SuppressWarnings("SuspiciousMethodCalls")
            List<Object> values = headers.get(args[0]);
            yield values == null ? null : String.join(",", values.stream().map(Object::toString).toList());
          }
          default -> throw new UnsupportedOperationException(method.getName());
        }
    );
  }

  @Test
  void derivesTagsForSingleModelsInBothRepresentations() {
    EntityTagResponseFilter filter = new EntityTagResponseFilter(() -> null);
    MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
    Generic item = new Generic();
    item.setModified(MODIFIED);
    filter.filter(null, response(200, item, headers));
    assertEquals(new EntityTag("2026-12-02T17:00:00Z"), headers.getFirst(ETAG));

    headers.clear();
    filter.filter(null, response(200, List.of(item), headers));
    assertEquals(new EntityTag("2026-12-02T17:00:00Z"), headers.getFirst(ETAG));

    headers.clear();
    filter.filter(null, response(200, Result.success(List.of(item), 1), headers));
    assertEquals(new EntityTag("2026-12-02T17:00:00Z-dropchop"), headers.getFirst(ETAG));
  }

  @Test
  void variesSuccessesAndErrorsByAcceptWithoutDuplicatingExistingValues() {
    ContentTypeFilter filter = new ContentTypeFilter();
    MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
    headers.add(VARY, "Origin");
    filter.filter(null, response(200, null, headers));
    assertEquals(List.of("Origin", ACCEPT), headers.get(VARY));

    headers.putSingle(VARY, "Origin, accept");
    filter.filter(null, response(412, null, headers));
    assertEquals(List.of("Origin, accept"), headers.get(VARY));

    headers.clear();
    filter.filter(null, response(406, null, headers));
    assertEquals(List.of(ACCEPT), headers.get(VARY));
  }

  @Test
  void preservesExplicitTagsAndSkipsCollectionsAndErrors() {
    EntityTag explicit = new EntityTag("explicit");
    EntityTagResponseFilter filter = new EntityTagResponseFilter(() -> explicit);
    MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
    Generic item = new Generic();
    item.setModified(MODIFIED);
    filter.filter(null, response(200, List.of(item), headers));
    assertEquals(explicit, headers.getFirst(ETAG));

    EntityTag existing = new EntityTag("existing");
    headers.putSingle(ETAG, existing);
    filter.filter(null, response(200, List.of(item), headers));
    assertEquals(existing, headers.getFirst(ETAG));

    headers.clear();
    filter.filter(null, response(412, item, headers));
    assertNull(headers.getFirst(ETAG));

    EntityTagResponseFilter automatic = new EntityTagResponseFilter(() -> null);
    automatic.filter(null, response(200, List.of(item, item), headers));
    assertNull(headers.getFirst(ETAG));
    automatic.filter(null, response(200, new Generic(), headers));
    assertNull(headers.getFirst(ETAG));
  }
}
