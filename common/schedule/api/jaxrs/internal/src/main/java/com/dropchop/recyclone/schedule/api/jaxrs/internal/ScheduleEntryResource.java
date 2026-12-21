package com.dropchop.recyclone.schedule.api.jaxrs.internal;

import com.dropchop.recyclone.base.api.model.rest.Constants.Paths;
import com.dropchop.recyclone.base.api.model.rest.DynamicExecContext;
import com.dropchop.recyclone.base.api.model.security.Constants.Actions;
import com.dropchop.recyclone.base.api.model.security.Constants.Domains;
import com.dropchop.recyclone.base.api.model.security.annotations.RequiresAuthentication;
import com.dropchop.recyclone.base.api.model.security.annotations.RequiresPermissions;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleGenerationParams;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleQueryParams;
import com.dropchop.recyclone.base.dto.model.rest.Result;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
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
@Path(Paths.Schedule.ENTRY)
@Consumes(APPLICATION_JSON)
@DynamicExecContext(value = ScheduleQueryParams.class, dataClass = ScheduleEntry.class, internal = true)
@RequiresAuthentication
@RequiresPermissions(Domains.Schedule.ENTRY + PERM_DELIM + Actions.VIEW)
public interface ScheduleEntryResource {

  @GET
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  Result<ScheduleEntry> get();

  @GET
  @Produces(APPLICATION_JSON)
  List<ScheduleEntry> getRest();

  @GET
  @Path("{id}")
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  Result<ScheduleEntry> getById(@PathParam("id") UUID id);

  @GET
  @Path("{id}")
  @Produces(APPLICATION_JSON)
  List<ScheduleEntry> getByIdRest(@PathParam("id") UUID id);

  @POST
  @Path(Paths.SEARCH_SEGMENT)
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  Result<ScheduleEntry> search(ScheduleQueryParams params);

  @POST
  @Path(Paths.SEARCH_SEGMENT)
  @Produces(APPLICATION_JSON)
  List<ScheduleEntry> searchRest(ScheduleQueryParams params);

  @POST
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  @RequiresPermissions(Domains.Schedule.ENTRY + PERM_DELIM + Actions.CREATE)
  Result<ScheduleEntry> create(List<ScheduleEntry> entries);

  @POST
  @Produces(APPLICATION_JSON)
  @RequiresPermissions(Domains.Schedule.ENTRY + PERM_DELIM + Actions.CREATE)
  List<ScheduleEntry> createRest(List<ScheduleEntry> entries);

  @PUT
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  @RequiresPermissions(Domains.Schedule.ENTRY + PERM_DELIM + Actions.UPDATE)
  Result<ScheduleEntry> update(List<ScheduleEntry> entries);

  @PUT
  @Produces(APPLICATION_JSON)
  @RequiresPermissions(Domains.Schedule.ENTRY + PERM_DELIM + Actions.UPDATE)
  List<ScheduleEntry> updateRest(List<ScheduleEntry> entries);

  @DELETE
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  @RequiresPermissions(Domains.Schedule.ENTRY + PERM_DELIM + Actions.DELETE)
  Result<ScheduleEntry> delete(List<ScheduleEntry> entries);

  @DELETE
  @Produces(APPLICATION_JSON)
  @RequiresPermissions(Domains.Schedule.ENTRY + PERM_DELIM + Actions.DELETE)
  List<ScheduleEntry> deleteRest(List<ScheduleEntry> entries);

  @POST
  @Path("generate")
  @Produces(APPLICATION_JSON_DROPCHOP_RESULT)
  @DynamicExecContext(value = ScheduleGenerationParams.class, dataClass = ScheduleEntry.class, internal = true)
  @RequiresPermissions({
      Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.VIEW,
      Domains.Schedule.ENTRY + PERM_DELIM + Actions.VIEW,
      Domains.Schedule.ENTRY + PERM_DELIM + Actions.CREATE,
      Domains.Schedule.ENTRY + PERM_DELIM + Actions.DELETE
  })
  Result<ScheduleEntry> generate(ScheduleGenerationParams params);

  @POST
  @Path("generate")
  @Produces(APPLICATION_JSON)
  @DynamicExecContext(value = ScheduleGenerationParams.class, dataClass = ScheduleEntry.class, internal = true)
  @RequiresPermissions({
      Domains.Schedule.TEMPLATE + PERM_DELIM + Actions.VIEW,
      Domains.Schedule.ENTRY + PERM_DELIM + Actions.VIEW,
      Domains.Schedule.ENTRY + PERM_DELIM + Actions.CREATE,
      Domains.Schedule.ENTRY + PERM_DELIM + Actions.DELETE
  })
  List<ScheduleEntry> generateRest(ScheduleGenerationParams params);
}
