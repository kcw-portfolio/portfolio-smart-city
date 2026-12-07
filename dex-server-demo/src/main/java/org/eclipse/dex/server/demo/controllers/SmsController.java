package org.eclipse.dex.server.demo.controllers;

import static java.util.Objects.isNull;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.annotations.Permission;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.Sms.AvailableResponse;
import org.eclipse.dex.server.demo.db.models.Sms.SmsRequest;
import org.eclipse.dex.server.demo.db.models.Sms.SmsResponse;
import org.eclipse.dex.server.demo.db.models.SmsForm.SmsFormRequest;
import org.eclipse.dex.server.demo.db.models.SmsForm.SmsFormResponse;
import org.eclipse.dex.server.demo.db.models.SmsTemplate;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.SmsService;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Sms")
@Path("/text-messages")
@Consumes({MediaType.APPLICATION_JSON})
@Produces({MediaType.APPLICATION_JSON})
public class SmsController {

    private static final Logger LOG = LoggerFactory.getLogger(SmsController.class);
	
    private SmsService smsService = new SmsService();

    @Operation(description = "문자 발송 요청", responses = {
            @ApiResponse(responseCode = "200", description = "sms transfer success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})

    @POST
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response sendSms(@Context HttpServletRequest req, SmsRequest smsRequest) {
        Response response;

        String mode = AppConfig.getProperties().getProperty("smsUseClass");

        HttpSession session = req.getSession(false);


        try {

            if(mode == null) {
                throw new GwanakException(Response.Status.NOT_FOUND, "mode value not exist.");
            }

            User loginData = null;

            loginData = (User) session.getAttribute("LOGIN");

            SmsResponse smsResponse;

            Long form = smsRequest.getForm();

            Map<String,String> map = smsRequest.getArguments();

            if(form == null) {
                if(isNull(map) || map.isEmpty()){
                    smsResponse = smsService.sendSms(loginData.getSeq(), smsRequest, Integer.parseInt(mode));
                } else {
                	smsResponse = smsService.sendTemplate(loginData.getSeq(), smsRequest, map, Integer.parseInt(mode));
                }
            } else {
            	smsResponse = smsService.sendForm(loginData.getSeq(), form, Integer.parseInt(mode));
            }
            response = Response.status(Response.Status.OK).entity(smsResponse).build();

        } catch (Exception e) {
            e.printStackTrace();
            response = ErrorResponseHelper.createErrorResponse(e);
        }
        return response;
    }

    @Operation(description = "문자 폼 등록", responses = {
            @ApiResponse(responseCode = "200", description = "Sms form create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @POST
    @Path("/forms")
// 권한 없음
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response insertForm(SmsFormRequest smsFormRequest, @Context HttpServletRequest req) {


        Response response;

        try {

            if (smsFormRequest == null) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
            }

            if ((smsFormRequest.getBody() == null || "".equals(smsFormRequest.getBody()))) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "Empty body.");
            }

            SmsFormResponse inserted = smsService.insertForm(req, smsFormRequest);

            String filterJsonString = JsonUtil.getFilterJsonString(inserted, SmsFormResponse.DEFAULT_FILTER);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }
    
    @Operation(description = "문자 폼 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Sms form list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})

    @GET
    @Path("/forms")
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
//    @Permission("user/account/read")
    @Produces({MediaType.APPLICATION_JSON})
    public Response findAllForm(@Context HttpServletRequest req) {

        Response response;

        SearchParam searchParam = null;

//        String filter = SmsFormResponse.DEFAULT_FILTER;
        String filter = null;

        Object result;
        String filterJsonString;

        try {

            if (req.getParameterMap().size() > 0) {
                searchParam = new SearchParam(req, null);
            }

            if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
                filter = searchParam.getFilter();
            }

            result = smsService.findSmsFormAll(searchParam);

            filterJsonString = JsonUtil.getFilterJsonString(result, filter);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();
//            response = Response.status(Response.Status.OK).entity(result).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }
        return response;
    }
    
    @Operation(description = "문자 폼 단일 수정", responses = {
            @ApiResponse(responseCode = "200", description = "Sms form update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @PATCH
    @Path("/forms/{seq}")
 // 권한 없음
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateTemplate(SmsFormRequest smsFormRequest, @Context HttpServletRequest req, @PathParam("seq") Long seq) {
        Response response;
        String filter = SmsFormRequest.DEFAULT_FILTER;

        try {

            SmsFormRequest updated = smsService.updateForm(req, seq, smsFormRequest);

            String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }
    
    @Operation(description = "문자 폼 다중 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Sms template remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "Seq not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @DELETE
    @Path("/forms/{seq_list}")
//    @Permission("user/account/delete")
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces({MediaType.APPLICATION_JSON})
    public Response deleteForm(@PathParam("seq_list") String list) {

        Response response;
        String[] seqList = list.split(",");

        try {

            if (seqList.length == 0) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "Invalid request.");
            }

            smsService.deleteForm(seqList);

            response = Response.status(Response.Status.OK).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }

    @Operation(description = "문자 발송 이력 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Sms transfer history list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})

    @GET
    @Path("/histories")
//    @Permission("user/account/read")
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Produces({MediaType.APPLICATION_JSON})
    public Response findAllHistory(@Context HttpServletRequest req) {

        Response response;

        SearchParam searchParam = null;

        String filter = SmsRequest.DEFAULT_FILTER;

        Object result;
        String filterJsonString;

        try {

            if (req.getParameterMap().size() > 0) {
                searchParam = new SearchParam(req, null);
            }

            if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
                filter = searchParam.getFilter();
            }

            result = smsService.findSmsAll(searchParam);

            filterJsonString = JsonUtil.getFilterJsonString(result, filter);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }
        return response;
    }
    
    @Operation(description = "문자 서식 등록", responses = {
            @ApiResponse(responseCode = "200", description = "Sms template create success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @POST
    @Path("/templates")
//    @Permission("user/account/write")
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_JSON})
    public Response insertTemplate(SmsTemplate smsTemplate) {

        Response response;

        try {

            if (smsTemplate == null) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
            }

            if (smsTemplate.getId() == null) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "Empty id.");
            }

            if ((smsTemplate.getBody() == null || "".equals(smsTemplate.getBody()))) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "Empty body.");
            }

            smsTemplate.setInserted(new Date());

            SmsTemplate inserted = smsService.insertTemplate(smsTemplate);

            String filterJsonString = JsonUtil.getFilterJsonString(inserted, SmsTemplate.DEFAULT_FILTER_ALL);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }
    
    @Operation(description = "문자 서식 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Sms template list."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})

    @GET
    @Path("/templates")
//    @Permission("user/account/read")
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Produces({MediaType.APPLICATION_JSON})
    public Response findAllTemplate(@Context HttpServletRequest req) {

        Response response;

        SearchParam searchParam = null;

        String filter = SmsTemplate.DEFAULT_FILTER;

        Object result;
        String filterJsonString;

        try {

            LoginInfo loginInfo = LoginInfo.getLoginInfo(req);

            if (req.getParameterMap().size() > 0) {
                searchParam = new SearchParam(req, null);
            }

            if (searchParam != null && searchParam.getFilter() != null && !"".equals(searchParam.getFilter())) {
                filter = searchParam.getFilter();
            }

            result = smsService.findSmsTemplateAll(searchParam);

            filterJsonString = JsonUtil.getFilterJsonString(result, filter);
            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }
        return response;
    }

    @Operation(description = "문자 서식 개별 조회", responses = {
            @ApiResponse(responseCode = "200", description = "Sms template."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "Seq not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @GET
    @Path("/templates/{seq}")
//    @Permission(value = "user/account/read"/*, allow_self = true*/)
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Produces({MediaType.APPLICATION_JSON})
    public Response findTemplateOneByUserSeq(@PathParam("seq") Long seq) {
        Response response;
        String filter = SmsTemplate.DEFAULT_FILTER_ALL;

        try {

            if (seq == null) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "No Content.");
            }

            SmsTemplate find = smsService.findTemplateOneBySeq(seq);

            if (find == null) {
                throw new GwanakException(Response.Status.NOT_FOUND, "Sms template not exist.");
            }

            String filteredJsonString = JsonUtil.getFilterJsonString(find, filter);
            response = Response.status(Response.Status.OK).entity(filteredJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }
    
    @Operation(description = "문자 서식 다중 수정", responses = {
            @ApiResponse(responseCode = "200", description = "Sms template multiple update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @PATCH
    @Path("/templates")
//    @Permission(value = "user/account/write"/*, allow_self = true, need_passwd_check = true*/)
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateMultipleTemplate(List<SmsTemplate> smsTemplate) {
        Response response;
        String filter = SmsTemplate.DEFAULT_FILTER_ALL;

        try {

            List<SmsTemplate> updated = smsService.updateMultipleTemplate(smsTemplate);

            String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }

    @Operation(description = "문자 서식 단일 수정", responses = {
            @ApiResponse(responseCode = "200", description = "Sms template update success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @PATCH
    @Path("/templates/{seq}")
//    @Permission(value = "user/account/write"/*, allow_self = true, need_passwd_check = true*/)
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Consumes({MediaType.APPLICATION_JSON})
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateTemplate(SmsTemplate smsTemplate, @PathParam("seq") Long seq) {
        Response response;
        String filter = SmsTemplate.DEFAULT_FILTER_ALL;

        try {

            SmsTemplate updated = smsService.updateTemplate(seq, smsTemplate);

            String filterJsonString = JsonUtil.getFilterJsonString(updated, filter);

            response = Response.status(Response.Status.OK).entity(filterJsonString).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }
    
    @Operation(description = "문자 서식 다중 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "Sms template remove success."),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "404", description = "Seq not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @DELETE
    @Path("/templates/{seq_list}")
//    @Permission("user/account/delete")
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces({MediaType.APPLICATION_JSON})
    public Response deleteSms(@PathParam("seq_list") String list) {

        Response response;
        String[] seqList = list.split(",");

        try {

            if (seqList.length == 0) {
                throw new GwanakException(Response.Status.BAD_REQUEST, "Invalid request.");
            }

            smsService.deleteTemplate(seqList);

            response = Response.status(Response.Status.OK).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }

    @Operation(description = "발송 가능 상태 조회", responses = {
            @ApiResponse(responseCode = "200", description = "sms transfer available"),
            @ApiResponse(responseCode = "400", description = "Bad request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
    @GET
    @Path("/available")
//    @Permission(value = "user/account/read", allow_self = true)
    @Permission("events/112A/write,events/112B/write,events/119F/write,events/DSC/write,events/DUC/write,events/112A/rest,events/112B/rest,events/119F/rest,events/DSC/rest,events/DUC/rest")
    @Produces({MediaType.APPLICATION_JSON})
    public Response smsAvailable(@Context HttpServletRequest req) {

        Response response;

        try {

            AvailableResponse find = smsService.smsAvailable();

            if (find == null) {
                throw new GwanakException(Response.Status.NOT_FOUND, "Sms transfer available info not exist.");
            }

            response = Response.status(Response.Status.OK).entity(find).build();

        } catch (Exception e) {
            response = ErrorResponseHelper.createErrorResponse(e);
            e.printStackTrace();
        }

        return response;
    }   

}
