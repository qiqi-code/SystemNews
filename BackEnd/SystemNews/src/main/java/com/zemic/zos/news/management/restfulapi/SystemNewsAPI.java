package com.zemic.zos.news.management.restfulapi;

import com.actionsoft.bpms.commons.mvc.view.ResponseObject;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.bind.annotation.Controller;
import com.actionsoft.bpms.server.bind.annotation.HandlerType;
import com.actionsoft.bpms.util.UUIDGener;
import com.actionsoft.exception.AWSException;
import com.alibaba.fastjson.JSON;
import com.zemic.zos.news.management.command.*;
import com.zemic.zos.news.management.service.*;
import com.zemic.zos.news.management.util.OrgUtil;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Controller(type = HandlerType.RESTFUL, apiName = "snapp", desc = "体系快讯API")
@Path("/v1")
@OpenAPIDefinition(info = @Info(title = "api", description = "体系快讯API", version = "v1"))
@ApiResponses({@ApiResponse(responseCode = "500", description = "",
        content = {@Content(mediaType = "text/plain")}),
        @ApiResponse(responseCode = "401", description = "未授权，请使用发布服务对应的身份策略的access_key和secret鉴权",
                content = {@Content(mediaType = "text/plain")})})
public class SystemNewsAPI {

    @Operation(description = "新增快讯")
    @Path("/createNews/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createNews(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                               String newsCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            NewsCommand command = JSON.parseObject(newsCommand, NewsCommand.class);
            new NewsService(userContext).create(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "删除快讯")
    @Path("/deleteNews/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteVehicle(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new NewsService(userContext).deleteNews(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "更新快讯")
    @Path("/updateNews/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response updateVehicle(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  String newsCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            NewsCommand command = JSON.parseObject(newsCommand, NewsCommand.class);
            new NewsService(userContext).update(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "分页查询快讯")
    @Path("/queryNewsByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryNewsByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                    @QueryParam("isSend") @Parameter(name = "isSend", description = "是否发送", required = true) boolean isSend,
                                    @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                    @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                    @QueryParam("search") @Parameter(name = "search", description = "模糊匹配快讯标题", required = false) String search) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);

            responseObjectOk.setData(new NewsService(userContext).queryNewsByPage(currentPage, pageSize, search, isSend));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "快讯详情")
    @Path("/queryNewsView/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryNewsView(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);

            responseObjectOk.setData(new NewsService(userContext).queryNewsView(id));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "分页查询快讯首页")
    @Path("/queryNewsByHomePage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response queryVehicleByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                       String newsHomeCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            NewsHomeCommand command = JSON.parseObject(newsHomeCommand, NewsHomeCommand.class);
            responseObjectOk.setData(new NewsService(userContext).queryNewsByHomePage(command));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询人员信息")
    @Path("/userAll/{sid}")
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

    @Operation(description = "新增管理员")
    @Path("/createManager/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createManager(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  String managerCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            ManagerCommand command = JSON.parseObject(managerCommand, ManagerCommand.class);
            new ManagerService(userContext).create(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "移除管理员")
    @Path("/deleteManager/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteManager(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                  @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new ManagerService(userContext).deleteManager(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询管理员")
    @Path("/queryManager/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response queryManager(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new ManagerService(userContext).queryManagerList());
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }


    @Operation(description = "新增订阅号")
    @Path("/createSubscriptionAccount/{sid}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createSubscriptionAccount(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                              String subscriptionAccountCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            SubscriptionAccountCommand command = JSON.parseObject(subscriptionAccountCommand, SubscriptionAccountCommand.class);
            new SubscriptionAccountService(userContext).create(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "生成UUID")
    @Path("/queryUuid/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryUuid(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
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

    @Operation(description = "更新订阅号信息")
    @Path("/updateSubscriptionAccount/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response updateSubscriptionAccount(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                              String subscriptionAccountCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            SubscriptionAccountCommand command = JSON.parseObject(subscriptionAccountCommand, SubscriptionAccountCommand.class);
            new SubscriptionAccountService(userContext).update(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "删除订阅号信息")
    @Path("/deleteSubscriptionAccount/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteSubscriptionAccount(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                              @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new SubscriptionAccountService(userContext).deleteSubscriptionAccount(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询订阅号下拉框")
    @Path("/querySubscriptionAccountDropdown/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response querySubscriptionAccountDropdown(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionAccountService(userContext).querySubscriptionAccountDropdown());
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "分页查询订阅号信息")
    @Path("/querySubscriptionAccountByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response querySubscriptionAccountByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                                   @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                                   @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                                   @QueryParam("search") @Parameter(name = "search", description = "模糊匹配订阅号名字", required = false) String search) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionAccountService(userContext).querySubscriptionAccountByPage(currentPage, pageSize, search));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "订阅号信息")
    @Path("/querySubscriptionAccountById/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response querySubscriptionAccountById(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                                 @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionAccountService(userContext).querySubscriptionAccountById(id));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询统计")
    @Path("/queryStat/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response queryStat(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                                   @QueryParam("search") @Parameter(name = "search", description = "模糊匹配订阅号名字", required = false) String search,
                                                   @QueryParam("statDate") @Parameter(name = "statDate", description = "时间", required = false) String statDate) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionAccountService(userContext).queryStat(search, statDate));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询个人中心订阅号")
    @Path("/subscribed/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createPersonalSubscribe(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                            String personalSubscribeCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            PersonalSubscribeCommand command = JSON.parseObject(personalSubscribeCommand, PersonalSubscribeCommand.class);
            responseObjectOk.setData(new SubscriptionService(userContext).queryPersonalSubscribe(command));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "订阅申请/退订申请")
    @Path("/doSubscriptionApply/{sid}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response doSubscriptionApply(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                        String subscriptionCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            SubscriptionCommand command = JSON.parseObject(subscriptionCommand, SubscriptionCommand.class);
            new SubscriptionService(userContext).doSubscriptionApply(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "订阅审批/退订审批")
    @Path("/doSubscriptionConfirm/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response doSubscriptionConfirm(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                          String newsApprovalCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            NewsApprovalCommand command = JSON.parseObject(newsApprovalCommand, NewsApprovalCommand.class);
            new SubscriptionService(userContext).doSubscriptionConfirm(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "分页查询订阅审批列表")
    @Path("/querySubscriptionByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response querySubscriptionByPage(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                            @QueryParam("currentPage") @Parameter(name = "currentPage", description = "当前页", required = true) String currentPage,
                                            @QueryParam("pageSize") @Parameter(name = "pageSize", description = "页面Size", required = true) String pageSize,
                                            @QueryParam("status") @Parameter(name = "search", description = "申请状态", required = false) Integer status) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionService(userContext).querySubscriptionByPage(currentPage, pageSize, status));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "新增订阅分组")
    @Path("/createSubscriptionGroup/{sid}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response createSubscriptionGroup(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                            String subscriptionGroupCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            SubscriptionGroupCommand command = JSON.parseObject(subscriptionGroupCommand, SubscriptionGroupCommand.class);
            new SubscriptionGroupService(userContext).create(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "更新订阅分组信息")
    @Path("/updateSubscriptionGroup/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response updateSubscriptionGroup(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                            String subscriptionGroupCommand) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            SubscriptionGroupCommand command = JSON.parseObject(subscriptionGroupCommand, SubscriptionGroupCommand.class);
            new SubscriptionGroupService(userContext).update(command);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "删除订阅分组信息")
    @Path("/deleteSubscriptionGroup/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @POST
    public Response deleteSubscriptionGroup(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                            @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            new SubscriptionGroupService(userContext).deleteSubscriptionGroup(id);
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "查询订阅分组下拉框")
    @Path("/querySubscriptionGroupDropdown/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response querySubscriptionGroupDropdown(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionGroupService(userContext).querySubscriptionGroupDropdown());
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "分页查询订阅分组信息")
    @Path("/querySubscriptionGroupByPage/{sid}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response querySubscriptionGroup(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionGroupService(userContext).querySubscriptionGroup());
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        }
    }

    @Operation(description = "订阅分组信息")
    @Path("/querySubscriptionGroupById/{sid}/{id}")
    @Consumes({"application/json"})
    @Produces(MediaType.APPLICATION_JSON)
    @GET
    public Response querySubscriptionGroupById(@PathParam("sid") @Parameter(name = "sid", description = "当前用户会话sid", required = true) String sid,
                                               @PathParam("id") @Parameter(name = "id", description = "业务Id", required = true) String id) {
        try {
            ResponseObject responseObjectOk = ResponseObject.newOkResponse();
            UserContext userContext = UserContext.fromSessionId(sid);
            responseObjectOk.setData(new SubscriptionGroupService(userContext).querySubscriptionGroupById(id));
            return Response.ok(JSON.toJSONString(responseObjectOk)).header("Content-Type", "application/json").build();
        } catch (AWSException e) {
            return Response.status(Integer.parseInt(e.getAPIErrorCode())).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(JSON.toJSONString(ResponseObject.newErrResponse(e.getMessage()))).header("Content-Type", "application/json").build();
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
            responseObjectOk.setData(new ManagerService(userContext).getUserInfo());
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
