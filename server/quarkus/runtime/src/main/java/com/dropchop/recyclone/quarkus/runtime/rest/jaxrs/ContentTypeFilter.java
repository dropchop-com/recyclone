package com.dropchop.recyclone.quarkus.runtime.rest.jaxrs;

import jakarta.ws.rs.ConstrainedTo;
import jakarta.ws.rs.RuntimeType;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.MediaType;

import java.util.Arrays;

import static jakarta.ws.rs.core.HttpHeaders.ACCEPT;
import static jakarta.ws.rs.core.HttpHeaders.VARY;

/**
 * Defaults missing or wildcard Accept headers to JSON and varies REST responses by Accept.
 *
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 16. 01. 22.
 */
@PreMatching
@ConstrainedTo(RuntimeType.SERVER)
@SuppressWarnings("unused")
public class ContentTypeFilter implements ContainerRequestFilter, ContainerResponseFilter {

  @Override
  public void filter(ContainerRequestContext ctx) {
    String ctp = ctx.getHeaderString(ACCEPT);
    if (ctp == null) {
      ctx.getHeaders().putSingle(ACCEPT, "application/json; charset=UTF-8");
    }
    if (MediaType.WILDCARD.equals(ctp)) {
      ctx.getHeaders().putSingle(ACCEPT, "application/json; charset=UTF-8");
    }
  }

  @Override
  public void filter(ContainerRequestContext request, ContainerResponseContext response) {
    String vary = response.getHeaderString(VARY);
    if (vary == null || Arrays.stream(vary.split(",")).map(String::trim)
        .noneMatch(header -> ACCEPT.equalsIgnoreCase(header) || "*".equals(header))) {
      response.getHeaders().add(VARY, ACCEPT);
    }
  }
}
