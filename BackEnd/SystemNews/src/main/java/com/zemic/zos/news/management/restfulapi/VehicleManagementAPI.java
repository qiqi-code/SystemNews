package com.zemic.zos.news.management.restfulapi;

import com.actionsoft.bpms.bpmn.engine.model.run.delegate.EAITaskInstance;
import com.actionsoft.bpms.commons.formfile.model.delegate.FormFile;
import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.exception.AWSException;
import com.actionsoft.sdk.local.SDK;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.zemic.zos.news.management.command.*;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import com.zemic.zos.news.management.service.*;
import com.zemic.zos.news.management.util.ExcelGenerator;
import com.zemic.zos.news.management.util.OrgUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.apache.commons.collections4.CollectionUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

//@Controller(type = HandlerType.RESTFUL, apiName = "vmapp", desc = "车辆管理业务API")
//@Path("/v1")
//@OpenAPIDefinition(info = @Info(title = "api", description = "车辆管理业务API", version = "v1"))
//@ApiResponses({@ApiResponse(responseCode = "500", description = "",
//        content = {@Content(mediaType = "text/plain")}),
//        @ApiResponse(responseCode = "401", description = "未授权，请使用发布服务对应的身份策略的access_key和secret鉴权",
//                content = {@Content(mediaType = "text/plain")})})

public class VehicleManagementAPI {

    @Operation(description = "兼职部门")
    @Path("/userDepartments/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response userDepartments(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            CommonService commonService = new CommonService();
            responseObjectOk.setData(commonService.getUserDepartments(userContext.getUID()));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse("查询部门信息异常"))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "生成UUID")
    @Path("/uuid/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response uuid(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(UUIDGener.getUUID());
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse("查询部门信息异常"))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "公共下拉框查询")
    @Path("/dropdown/{dropdownType}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response dropdown(@PathParam("dropdownType") @Parameter(name = "dropdownType", description = "单位Id", required = true) String dropdownType) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            CommonService commonService = new CommonService();
            responseObjectOk.setData(commonService.dropdown(dropdownType));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse("查询部门信息异常"))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "根据单位Id查询所有下级部门")
    @Path("/departmentDrop/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response departmentDrop(@PathParam("sid") @Parameter(name = "sid", description = "人员sessionId", required = true) String sid) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            OrgUtil orgUtil = new OrgUtil();
            responseObjectOk.setData(orgUtil.queryDepartmentList(userContext, false));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse("查询部门信息异常"))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "根据单位Id查询所有下级部门和用户")
    @Path("/departmentAndUserDrop/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response departmentAndUserDrop(@PathParam("sid") @Parameter(name = "sid", description = "人员sessionId", required = true) String sid) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            OrgUtil orgUtil = new OrgUtil();
            responseObjectOk.setData(orgUtil.queryDepartmentList(userContext, true));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse("查询部门信息异常"))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "新增司机")
    @Path("/createDriver/{sid}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createDriver(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                 String driverCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            DriverCommand command = JSON.parseObject(driverCommand, DriverCommand.class);
            new DriverService(userContext).create(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "更新司机信息")
    @Path("/updateDriver/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response updateDriver(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                 String driverCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            DriverCommand command = JSON.parseObject(driverCommand, DriverCommand.class);
            new DriverService(userContext).update(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "删除司机信息")
    @Path("/deleteDriver/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteDriver(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                 @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new DriverService(userContext).deleteDriver(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询司机下拉框")
    @Path("/queryDriverDropdown/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryDriverDropdown(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new DriverService(userContext).queryDriverDropdown());
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "分页查询司机信息")
    @Path("/queryDriverByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryDriverByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                      @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                      @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                      @QueryParam("search") @Parameter(name = "search", description = "模糊匹配司机名字", required = false) String search) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new DriverService(userContext).queryDriverByPage(currentPage, pageSize, search));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "司机信息")
    @Path("/queryDriverById/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryDriverById(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                    @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new DriverService(userContext).queryDriverById(id));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }


    @Operation(description = "新增车辆")
    @Path("/createVehicle/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createVehicle(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  String vehicleCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            VehicleCommand command = JSON.parseObject(vehicleCommand, VehicleCommand.class);
            new VehicleService(userContext).create(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "更新车辆")
    @Path("/updateVehicle/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response updateVehicle(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  String vehicleCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            VehicleCommand command = JSON.parseObject(vehicleCommand, VehicleCommand.class);
            new VehicleService(userContext).update(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "停用启用车辆")
    @Path("/enableVehicle/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response enableVehicle(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  @PathParam("id") @Parameter(name = "id", description = "车辆", required = true) String id,
                                  @QueryParam("enabled") @Parameter(name = "enabled", description = "启用停用", required = true) Boolean enabled) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new VehicleService(userContext).enableVehicle(id, enabled);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }


    @Operation(description = "删除车辆")
    @Path("/deleteVehicle/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteVehicle(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new VehicleService(userContext).deleteVehicle(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }


    @Operation(description = "查询车辆")
    @Path("/vehicleDropdown/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response vehicleDropdown(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                    @QueryParam("type") @Parameter(name = "type", description = "当前用户会话sid", required = true) String type) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            VehicleService vehicleService = new VehicleService(userContext);
            responseObjectOk.setData(vehicleService.queryVehicleDropdown(type));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse("查询车辆失败！"))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "分页查询车辆信息")
    @Path("/queryVehicleByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryVehicleByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                       @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                       @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                       @QueryParam("search") @Parameter(name = "search", description = "模糊匹配品牌、车牌号", required = false) String search) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new VehicleService(userContext).queryVehicleByPage(currentPage, pageSize, search));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "车辆信息")
    @Path("/queryVehicle/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryVehicle(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                 @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new VehicleService(userContext).queryVehicleById(id));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "用车申请")
    @Path("/queryVehicleApplicationByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryVehicleApplicationByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                                  @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                                  @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                                  @QueryParam("isApproval") @Parameter(name = "isApproval", description = "审批通过1， 未审批通过0", required = false) Integer isApproval,
                                                  @QueryParam("startTime") @Parameter(name = "startTime", description = "开始时间", required = false) String startTime,
                                                  @QueryParam("endTime") @Parameter(name = "endTime", description = "结束时间", required = false) String endTime) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new VehicleApplicationService(userContext).queryVehicleApplicationByPage(currentPage, pageSize, isApproval != null && isApproval == 1, startTime, endTime));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "新增用车申请")
    @Path("/createVehicleApplication/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createVehicleApplication(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                             String vehicleCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            VehicleApplicationCommand command = JSON.parseObject(vehicleCommand, VehicleApplicationCommand.class);
            new VehicleApplicationService(userContext).create(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "取消用车申请")
    @Path("/cancelVehicleApplication/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response cancelApplication(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                      @PathParam("id") @Parameter(name = "id", description = "当前用户会话sid", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new VehicleApplicationService(userContext).cancelApplication(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "编辑用车申请")
    @Path("/updateVehicleApplication/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response updateVehicleApplication(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                             String vehicleCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            VehicleApplicationCommand command = JSON.parseObject(vehicleCommand, VehicleApplicationCommand.class);
            new VehicleApplicationService(userContext).updateVehicleApplication(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询待审批")
    @Path("/queryUnApprovalApplicationByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryUnApprovalApplicationByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                                     @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                                     @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new VehicleApplicationService(userContext).queryUnApprovalApplicationByPage(currentPage, pageSize));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询已审批")
    @Path("/queryApprovalApplicationByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryApprovalApplicationByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                                   @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                                   @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                                   @QueryParam("startTime") @Parameter(name = "startTime", description = "开始时间", required = false) String startTime,
                                                   @QueryParam("endTime") @Parameter(name = "endTime", description = "结束时间", required = false) String endTime) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new VehicleApplicationService(userContext).queryApprovalApplicationByPage(currentPage, pageSize, startTime, endTime));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询用车申请")
    @Path("/queryApprovalInfoById/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryApprovalInfoById(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                          @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new VehicleApplicationService(userContext).queryApprovalInfoById(id));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "删除用车申请")
    @Path("/deleteVehicleApplication/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteVehicleApplication(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                             @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new VehicleApplicationService(userContext).deleteVehicleApplication(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "审批")
    @Path("/approval/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response approval(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                             String approvalCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            ApprovalCommand command = JSON.parseObject(approvalCommand, ApprovalCommand.class);
            new VehicleApplicationService(userContext).approval(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "文件上传")
    @Path("/upload/{sid}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response upload(
            @PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
            @QueryParam("fileName") @Parameter(name = "fileName", description = "fileName", required = true) String fileName,
            @QueryParam("boId") @Parameter(name = "boId", description = "boId", required = true) String boId,
            @QueryParam("orderIndex") @Parameter(name = "orderIndex", description = "排序", required = true) Integer orderIndex,
            @QueryParam("boName") @Parameter(name = "boName", description = "boName", required = true) String boName,
            @FormDataParam("file") InputStream inputStream
    ) {
        try {
            byte[] buffer = new byte[1024];
            int length;
            int totalLength = 0;
            // 从输入流读取数据到缓冲区，然后将缓冲区的数据写入输出流
            while ((length = inputStream.read(buffer)) > 0) {
                totalLength += length;
            }

            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            FileCommand command = new FileCommand(fileName, totalLength, boId, boName, orderIndex);
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new CommonService().upFiles(command, inputStream, userContext));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "文件删除")
    @Path("/deleteFile/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteFile(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                               @QueryParam("fileId") @Parameter(name = "fileId", description = "fileId", required = true) String fileId
    ) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            SDK.getBOAPI().removeFile(fileId);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "获取文件")
    @Path("/download/{sid}")
    @GET
    public String download(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                           @QueryParam("fileId") @Parameter(name = "fileId", description = "fileId", required = true) String fileId,
                           @QueryParam("boId") @Parameter(name = "boId", description = "boId", required = true) String boId
    ) {
        Response.ResponseBuilder responseBuilder = Response.ok();
        ResponseObject responseObjectOk = ResponseObject.newOkResponse();
        UserContext userContext = UserContext.fromSessionId(sid);
        List<FormFile> fileList = SDK.getBOAPI().getFiles(boId, "FILES");
        FormFile result;
        if (CollectionUtils.isEmpty(fileList) || fileList.stream().noneMatch(x -> x.getId().equals(fileId))) {
            throw new AWSDataAccessException("文件不存在！");
        }
        result = fileList.stream().filter(x -> x.getId().equals(fileId)).findFirst().get();
        return SDK.getBOAPI().getFileDCContext(result).getDownloadURL();
    }


    @Operation(description = "出车列表")
    @Path("/vehicleOut/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response vehicleOut(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                               @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                               @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize
    ) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleDispatchService vehicleDispatchService = new VehicleDispatchService(userContext);
            responseObjectOk.setData(vehicleDispatchService.queryVehicleOutByPage(currentPage, pageSize));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "出车还车")
    @Path("/vehicleUse/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response vehicleUse(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                               String executeCommand) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleDispatchService vehicleDispatchService = new VehicleDispatchService(userContext);
            ApplicationExecuteCommand command = JSON.parseObject(executeCommand, ApplicationExecuteCommand.class);
            vehicleDispatchService.updateVehicleApplication(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "用户信息")
    @Path("/userInfo/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response userInfo(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            CommonService commonService = new CommonService();
            responseObjectOk.setData(commonService.getUserInfo(userContext));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "出车记录")
    @Path("/vehicleOutRecord/{sid}/{vehicleId}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response vehicleOutRecord(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                     @PathParam("vehicleId") @Parameter(name = "vehicleId", description = "车辆Id", required = true) String vehicleId,
                                     @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                     @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleService vehicleService = new VehicleService(userContext);
            responseObjectOk.setData(vehicleService.vehicleOutRecord(vehicleId, null, currentPage, pageSize));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "出车记录")
    @Path("/driverOutRecord/{sid}/{driverId}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response driverOutRecord(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                    @PathParam("driverId") @Parameter(name = "driverId", description = "司机Id", required = true) String driverId,
                                    @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                    @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleService vehicleService = new VehicleService(userContext);
            responseObjectOk.setData(vehicleService.vehicleOutRecord(null, driverId, currentPage, pageSize));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "出车日历")
    @Path("/departureCalendar/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response departureCalendar(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                      @QueryParam("date") @Parameter(name = "date", description = "选中日期", required = true) String date) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleApplicationService vehicleApplicationService = new VehicleApplicationService(userContext);
            responseObjectOk.setData(vehicleApplicationService.departureCalendar(date));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "出车日历列表")
    @Path("/departureCalendarList/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response departureCalendarList(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                          @QueryParam("date") @Parameter(name = "date", description = "选中日期", required = true) String date,
                                          @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                          @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleApplicationService vehicleApplicationService = new VehicleApplicationService(userContext);
            responseObjectOk.setData(vehicleApplicationService.departureCalendarList(date, currentPage, pageSize));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "sessionId")
    @Path("/createTask/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public String sendMessage(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid) {
        UserContext userContext = UserContext.fromSessionId(sid);
        EAITaskInstance baiduTask
                = SDK.getTaskAPI().createEAITaskInstance(SystemNewsConstant.APP_Name,
                "e2f596b0-8e1a-40dd-bf8b-703b23b7c8d8",
                userContext.getUID(), userContext.getUID(), "用车申请详情",
                "./w?sid=@sid&cmd=com.awspaas.user.apps.vehiclemanagement_home#/edit-apply/2329f58d-032a-414d-9b86-1fac7dfc4565",
                1);
        return JSON.toJSONString(baiduTask);
//        return SDK.getNotificationAPI().sendMessage(userContext.getUID(), userContext.getUID(), "这是一项内容，<a href=\"http://10.10.66.245:10056/portal/r/w?sid=d60100eb-1bd5-41ee-99cb-3ee2fae9f5c0&cmd=com.awspaas.user.apps.vehiclemanagement_home#/\">点击这里访问示例网站</a>");
    }

    @Operation(description = "sessionId")
    @Path("/completeTask/{sid}/{taskId}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public void completeTask(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                             @PathParam("taskId") @Parameter(name = "taskId", description = "taskId", required = true) String taskId) {
        UserContext userContext = UserContext.fromSessionId(sid);
        SDK.getTaskAPI().completeEAITask(taskId);
    }

    @Operation(description = "出车调度")
    @Path("/dispatch/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response dispatch(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                             String dispatchCommand) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleDispatchService vehicleDispatchService = new VehicleDispatchService(userContext);
            List<DispatchCommand> command = JSONArray.parseArray(dispatchCommand, DispatchCommand.class);
            vehicleDispatchService.dispatch(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "编辑出车调度")
    @Path("/updateDispatch/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response updateDispatch(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                                   String dispatchCommand) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleDispatchService vehicleDispatchService = new VehicleDispatchService(userContext);
            List<DispatchCommand> command = JSONArray.parseArray(dispatchCommand, DispatchCommand.class);
            vehicleDispatchService.updateDispatch(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "取消出车调度")
    @Path("/cancelDispatch/{sid}/{id}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response cancelDispatch(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                                   @PathParam("id") @Parameter(name = "id", description = "id", required = true) String id) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleDispatchService vehicleDispatchService = new VehicleDispatchService(userContext);
            vehicleDispatchService.cancelDispatch(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }


    @Operation(description = "调度分页查询")
    @Path("/dispatchByPage/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response dispatchByPage(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                                   @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                   @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleApplicationService vehicleApplicationService = new VehicleApplicationService(userContext);
            responseObjectOk.setData(vehicleApplicationService.queryDispatchByPage(currentPage, pageSize));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "我的调度分页查询")
    @Path("/queryMyDispatchByPage/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryMyDispatchByPage(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                                   @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                   @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                   @QueryParam("startTime") @Parameter(name = "startTime", description = "开始时间", required = false) String startTime,
                                   @QueryParam("endTime") @Parameter(name = "endTime", description = "结束时间", required = false) String endTime,
                                   @QueryParam("search") @Parameter(name = "search", description = "模糊匹配申请单号、申请人名字", required = false) String search) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleApplicationService vehicleApplicationService = new VehicleApplicationService(userContext);
            responseObjectOk.setData(vehicleApplicationService.queryMyDispatchByPage(currentPage, pageSize, startTime, endTime, search));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "车务新增")
    @Path("/createVehicleService/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createVehicleService(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                                         String command) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            VehicleServiceService vehicleService = new VehicleServiceService(userContext);
            VehicleServiceCommand vehicleServiceCommand = JSON.parseObject(command, VehicleServiceCommand.class);
            vehicleService.create(vehicleServiceCommand);
            return Response.ok().header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "车务查询")
    @Path("/queryVehicleServiceByPage/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryVehicleServiceByPage(@PathParam("sid") @Parameter(name = "sid", description = "sid", required = true) String sid,
                                   @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                   @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                   @QueryParam("driver") @Parameter(name = "driver", description = "司机Id", required = false) String driver,
                                   @QueryParam("vehicle") @Parameter(name = "vehicle", description = "车辆", required = false) String vehicle) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleServiceService vehicleServiceService = new VehicleServiceService(userContext);
            responseObjectOk.setData(vehicleServiceService.queryVehicleServiceByPage(currentPage, pageSize, driver, vehicle));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "出车统计")
    @Path("/queryVehicleOutStatisticsByPage/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response vehicleOutStatistics(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                               @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                               @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                               @QueryParam("vehicleSource") @Parameter(name = "vehicleSource", description = "车辆来源", required = false) Integer vehicleSource,
                               @QueryParam("startTime") @Parameter(name = "startTime", description = "开始时间", required = false) String startTime,
                               @QueryParam("endTime") @Parameter(name = "endTime", description = "结束时间", required = false) String endTime
    ) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleDispatchService vehicleDispatchService = new VehicleDispatchService(userContext);
            responseObjectOk.setData(vehicleDispatchService.queryVehicleOutStatisticsByPage(currentPage, pageSize, vehicleSource, startTime, endTime));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "出车统计下载")
    @GET
    @Path("/downloadExcelUrl/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    public Response queryDownloadExcelData(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                           @QueryParam("startTime") @Parameter(name = "startTime", description = "开始时间", required = false) String startTime,
                                           @QueryParam("endTime") @Parameter(name = "endTime", description = "结束时间", required = false) String endTime,
                                           @QueryParam("vehicleSource") @Parameter(name = "vehicleSource", description = "车辆类型", required = false) Integer vehicleSource) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            VehicleApplicationService vehicleApplicationService = new VehicleApplicationService(userContext);
            List<Map<Integer, String>> data = vehicleApplicationService.queryDownloadData(startTime, endTime, vehicleSource);
            String downloadURL = ExcelGenerator.generateExcelFile(userContext, data);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            responseObjectOk.setData(downloadURL);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();

        }
    }

    @Operation(description = "出车统计")
    @Path("/vehicleOutStatisticsCount/{sid}")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response vehicleOutStatisticsCount(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                               @QueryParam("startTime") @Parameter(name = "startTime", description = "开始时间", required = false) String startTime,
                               @QueryParam("endTime") @Parameter(name = "endTime", description = "结束时间", required = false) String endTime
    ) {
        try {
            UserContext userContext = UserContext.fromSessionId(sid);
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            VehicleDispatchService vehicleDispatchService = new VehicleDispatchService(userContext);
            responseObjectOk.setData(vehicleDispatchService.queryVehicleOutStatisticsCount(startTime, endTime));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }
}
//1.时间精确到秒
//2.导出字段需要司机信息，申请信息
//3.派车数量 1
//4. 派车类型分三个 内部  租赁  网约
//5.配首页，每个人基础的都有那个申请和出车

