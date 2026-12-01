package com.dropchop.recyclone.quarkus.it.rest;

import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.quarkus.runtime.rest.jaxrs.ServiceErrorExceptionMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import static jakarta.ws.rs.core.HttpHeaders.ALLOW;
import static jakarta.ws.rs.core.HttpHeaders.CONTENT_ENCODING;
import static jakarta.ws.rs.core.HttpHeaders.CONTENT_LENGTH;
import static jakarta.ws.rs.core.HttpHeaders.RETRY_AFTER;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE;
import static jakarta.ws.rs.core.MediaType.TEXT_PLAIN_TYPE;
import static jakarta.ws.rs.core.Response.Status.BAD_REQUEST;
import static jakarta.ws.rs.core.Response.Status.METHOD_NOT_ALLOWED;
import static jakarta.ws.rs.core.Response.Status.SERVICE_UNAVAILABLE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ServiceErrorExceptionMapperTest {

  @Test
  void returnsAJsonResultWithTheOriginalStatusAndRetryHeader() throws Exception {
    try (Response original = Response.status(SERVICE_UNAVAILABLE).header(RETRY_AFTER, 2).build();
        Response mapped = new ServiceErrorExceptionMapper().toResponse(new WebApplicationException(original))) {
      assertEquals(SERVICE_UNAVAILABLE.getStatusCode(), mapped.getStatus());
      assertEquals("2", mapped.getHeaderString(RETRY_AFTER));
      assertEquals(APPLICATION_JSON_TYPE, mapped.getMediaType());
      assertEquals(ErrorCode.service_unavailable_error.name(),
          new ObjectMapper().readTree((String) mapped.getEntity()).at("/status/message/code").asText());
    }
  }

  @Test
  void replacesTheOriginalBodyAndPreservesTheAllowHeader() throws Exception {
    try (Response original = Response.status(METHOD_NOT_ALLOWED).allow("GET")
        .entity("old body").type(TEXT_PLAIN_TYPE)
        .header(CONTENT_LENGTH, 8).header(CONTENT_ENCODING, "gzip").build();
        Response mapped = new ServiceErrorExceptionMapper().toResponse(new WebApplicationException(original))) {
      assertEquals(METHOD_NOT_ALLOWED.getStatusCode(), mapped.getStatus());
      assertEquals("GET", mapped.getHeaderString(ALLOW));
      assertEquals(APPLICATION_JSON_TYPE, mapped.getMediaType());
      assertNull(mapped.getHeaderString(CONTENT_LENGTH));
      assertNull(mapped.getHeaderString(CONTENT_ENCODING));
      assertEquals(ErrorCode.data_error.name(),
          new ObjectMapper().readTree((String) mapped.getEntity()).at("/status/message/code").asText());
    }
  }

  @Test
  void preservesBadRequestFromBodyReader() throws Exception {
    WebApplicationException failure = new WebApplicationException(
        new IllegalArgumentException("Invalid input"), BAD_REQUEST
    );

    try (Response response = new ServiceErrorExceptionMapper().toResponse(failure)) {
      assertEquals(BAD_REQUEST.getStatusCode(), response.getStatus());
      assertEquals(
          ErrorCode.data_validation_error.name(),
          new ObjectMapper().readTree((String) response.getEntity()).at("/status/message/code").asText()
      );
    }
  }
}
