package com.dropchop.recyclone.quarkus.runtime.rest.jaxrs;

import com.dropchop.recyclone.base.api.model.invoke.ErrorCode;
import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.api.model.marker.HasOptimisticConcurrency;
import jakarta.ws.rs.core.EntityTag;
import jakarta.ws.rs.core.Response;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.OptionalInt;
import java.util.regex.Pattern;

public final class OptimisticConcurrency {

  private static final Pattern STRONG_TAG = Pattern.compile("\"[\\x21\\x23-\\x7e\\x80-\\xff]*\"");

  private static final String DROPCHOP_SUFFIX = "-dropchop";

  private OptimisticConcurrency() {
  }

  /**
   * Binds a single strong entity tag to the write parameters.
   */
  public static void bindIfMatch(HasOptimisticConcurrency params, String ifMatch) {
    if (ifMatch == null) {
      params.setExpectedRevision(null);
      return;
    }

    String tag = ifMatch.trim();
    if (!STRONG_TAG.matcher(tag).matches()) {
      throw new ServiceException(ErrorCode.precondition_validation_error,
          "If-Match must contain one strong entity tag");
    }
    params.setExpectedRevision(tag.substring(1, tag.length() - 1));
  }

  public static String requireExpectedRevision(HasOptimisticConcurrency params) {
    String revision = params.getExpectedRevision();
    if (revision == null) {
      throw new ServiceException(ErrorCode.precondition_required_error, "If-Match is required");
    }
    return revision;
  }

  /**
   * Builds a strong entity tag from the modification instant, with a separate tag for Dropchop JSON.
   */
  public static EntityTag modifiedEntityTag(ZonedDateTime modified, boolean dropchop) {
    String value = modified.toInstant().toString();
    return new EntityTag(dropchop ? value + DROPCHOP_SUFFIX : value);
  }

  /**
   * Reads the modification instant from either representation's entity tag.
   */
  public static ZonedDateTime requireExpectedModified(HasOptimisticConcurrency params) {
    String value = requireExpectedRevision(params);
    if (value.endsWith(DROPCHOP_SUFFIX)) {
      value = value.substring(0, value.length() - DROPCHOP_SUFFIX.length());
    }
    try {
      return Instant.parse(value).atZone(ZoneOffset.UTC);
    } catch (DateTimeParseException invalid) {
      throw new ServiceException(ErrorCode.precondition_validation_error,
          "If-Match must contain a modification timestamp ETag");
    }
  }

  public static OptionalInt preconditionStatus(ErrorCode code) {
    return switch (code) {
      case precondition_required_error -> OptionalInt.of(428);
      case precondition_validation_error -> OptionalInt.of(Response.Status.BAD_REQUEST.getStatusCode());
      case precondition_failed_error -> OptionalInt.of(Response.Status.PRECONDITION_FAILED.getStatusCode());
      default -> OptionalInt.empty();
    };
  }
}
