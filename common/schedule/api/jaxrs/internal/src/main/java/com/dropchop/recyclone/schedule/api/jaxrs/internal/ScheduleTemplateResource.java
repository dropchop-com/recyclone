package com.dropchop.recyclone.schedule.api.jaxrs.internal;

import com.dropchop.recyclone.base.api.model.rest.Constants.Paths;
import com.dropchop.recyclone.base.api.model.rest.DynamicExecContext;
import com.dropchop.recyclone.base.api.model.security.Constants.Actions;
import com.dropchop.recyclone.base.api.model.security.Constants.Domains;
import com.dropchop.recyclone.base.api.model.security.annotations.RequiresAuthentication;
import com.dropchop.recyclone.base.api.model.security.annotations.RequiresPermissions;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleQueryParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;

import java.util.List;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.rest.MediaType.APPLICATION_JSON_DROPCHOP_RESULT;
import static com.dropchop.recyclone.base.api.model.security.Constants.PERM_DELIM;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Path(Paths.Schedule.TEMPLATE)
@Consumes(APPLICATION_JSON)
@DynamicExecContext(value = ScheduleQueryParams.class, dataClass = ScheduleTemplate.class, internal = true)
@RequiresAuthentication
@RequiresPermissions(Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.VIEW)
public interface ScheduleTemplateResource {

  @GET
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  Result<ScheduleTemplate> get();

  @GET
  @Produces(APPLICATION_JSON)
  List<ScheduleTemplate> getRest();

  @GET
  @Path("{id}")
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  Result<ScheduleTemplate> getById(@PathParam("id") UUID id);

  @GET
  @Path("{id}")
  @Produces(APPLICATION_JSON)
  List<ScheduleTemplate> getByIdRest(@PathParam("id") UUID id);

  @POST
  @Path(Paths.SEARCH_SEGMENT)
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  Result<ScheduleTemplate> search(ScheduleQueryParams params);

  @POST
  @Path(Paths.SEARCH_SEGMENT)
  @Produces(APPLICATION_JSON)
  List<ScheduleTemplate> searchRest(ScheduleQueryParams params);

  @POST
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  @RequiresPermissions(Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.CREATE)
  Result<ScheduleTemplate> create(List<ScheduleTemplate> entries);

  @POST
  @Produces(APPLICATION_JSON)
  @RequiresPermissions(Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.CREATE)
  List<ScheduleTemplate> createRest(List<ScheduleTemplate> entries);

  @PUT
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  @RequiresPermissions(Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.UPDATE)
  Result<ScheduleTemplate> update(List<ScheduleTemplate> entries);

  @PUT
  @Produces(APPLICATION_JSON)
  @RequiresPermissions(Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.UPDATE)
  List<ScheduleTemplate> updateRest(List<ScheduleTemplate> entries);

  @DELETE
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  @RequiresPermissions(Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.DELETE)
  Result<ScheduleTemplate> delete(List<ScheduleTemplate> entries);

  @DELETE
  @Produces(APPLICATION_JSON)
  @RequiresPermissions(Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.DELETE)
  List<ScheduleTemplate> deleteRest(List<ScheduleTemplate> entries);
}
