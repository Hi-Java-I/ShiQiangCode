package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.response.PatientDoctorInfoVO;
import com.drstrong.health.assistant.service.IChatSummaryService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.domain.vo.ChatSummaryInfoVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryLogVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "沟通小结")
@RequestMapping("/chat-summary")
@RestController
@Slf4j
public class ImChatSummaryController {

    @Resource
    IChatSummaryService iChatSummaryService;

    @GetMapping("/get")
    @ApiOperation(value = "查询-沟通小结", httpMethod = "GET")
    public CommonResponse<ChatSummaryInfoVO> getChatSummary(@RequestParam("chatSummaryId") String chatSummaryId) {
        log.info(" getChatSummary start chatSummaryId:{}",chatSummaryId);
        return  CommonResponse.success(iChatSummaryService.getChatSummary(chatSummaryId));
    }

    @GetMapping("/page")
    @ApiOperation(value = "列表页-沟通小结", httpMethod = "GET")
    public CommonResponse<PageResult<ChatSummaryInfoVO>> getChatSummaryPage(@RequestParam("pageSize") int pageSize, @RequestParam("currPage") int currPage) {
        log.info(" getChatSummaryList start");
        return CommonResponse.success(iChatSummaryService.pageChatSummary(pageSize,currPage));
    }

    @GetMapping("/page-with-param")
    @ApiOperation(value = "获取某个医患私聊群下的沟通小结分页列表", httpMethod = "GET")
    public CommonResponse<PageResult<ChatSummaryInfoVO>> getChatSummaryPageParam(@RequestParam("pageSize") int pageSize,
                                                                                 @RequestParam("currPage") int currPage,
                                                                                 @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                                                 @RequestParam(value = "patientProfileId", required = false) Long patientProfileId,
                                                                                 @RequestParam("ucPatientId") Long ucPatientId) {
        log.info("getChatSummaryPageParam ucDoctorId={},ucPatientId={}", ucDoctorId, ucPatientId);
        return CommonResponse.success(iChatSummaryService.pageChatSummaryWithParam(pageSize, currPage, ucDoctorId, ucPatientId, patientProfileId));
    }

    @GetMapping("doctor/page-with-param")
    @ApiOperation(value = "医生端获取某个医患私聊群下的沟通小结分页列表", httpMethod = "GET")
    public CommonResponse<PageResult<ChatSummaryInfoVO>> getChatSummaryPageParamForDoctor(@RequestParam("pageSize") int pageSize,
                                                                                          @RequestParam("currPage") int currPage,
                                                                                          @RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                          @RequestParam("emPatientId") String emPatientId) {
            log.info("getChatSummaryPageParamForDoctor ucDoctorId={},emPatientId={}", ucDoctorId, emPatientId);

        // 将环信id转用户中心id。医生端传过来的患者id是环信的id， 以p开头
        Long ucPatientId = UserUtil.getUcUserIdByEmUserId(emPatientId);
        return CommonResponse.success(iChatSummaryService.pageChatSummaryWithParam(pageSize, currPage, ucDoctorId, ucPatientId));
    }

    @GetMapping("/page-log")
    @ApiOperation(value = "分页查询-聊天小结-操作记录", httpMethod = "GET")
    public CommonResponse<PageResult<ChatSummaryLogVO>> getChatSummaryLog(@RequestParam("chatSummaryId") String chatSummaryId, @RequestParam("pageSize") int pageSize, @RequestParam("currPage") int currPage ) {
        log.info(" getChatSummaryLog start chatSummaryId:{} ",chatSummaryId);
        return CommonResponse.success(iChatSummaryService.pageChatSummaryLog(chatSummaryId,pageSize,currPage));
    }

    @GetMapping("/get-doctor-patient-info")
    @ApiOperation(value = "获取私聊群医生患者信息", httpMethod = "GET")
    public CommonResponse<PatientDoctorInfoVO> getDoctorPatientInfo(@RequestParam("groupId") String groupId ) {
        log.info(" getDoctorPatientInfo groupId:{} ",groupId);
        return CommonResponse.success(iChatSummaryService.getDoctorPatientInfo(groupId));
    }

}
