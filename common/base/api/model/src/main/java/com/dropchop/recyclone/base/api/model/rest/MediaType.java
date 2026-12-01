package com.dropchop.recyclone.base.api.model.rest;

/**
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 29. 12. 21.
 */
@SuppressWarnings("unused")
public class MediaType {

  public static final String APPLICATION_JSON = "application/json";
  public static final String APPLICATION_JSON_DROPCHOP_RESULT = "application/vnd.dropchop.result+json";

  /**
   * Use in {@code @Produces} when plain JSON should win ties in content negotiation.
   */
  public static final String APPLICATION_JSON_DROPCHOP_RESULT_LOW_PRIORITY =
      APPLICATION_JSON_DROPCHOP_RESULT + ";qs=0.9";
}
