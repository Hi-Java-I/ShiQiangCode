package com.drstrong.health.im.api;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.service.IChatSummaryLogService;
import com.drstrong.health.im.service.IChatSummaryService;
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


/**
 * 沟通小结相关API
 */
@Api(tags = "服务间rpc接口-沟通小结")
@RequestMapping("/im/inner/chat-summary")
@RestController
@Slf4j
public class ImChatSummaryApi  {

    @Resource
    private IChatSummaryService chatSummaryService;

    @Resource
    private IChatSummaryLogService iChatSummaryLogService;

    @GetMapping("/get")
    @ApiOperation(value = "查询-沟通小结", httpMethod = "GET")
    public CommonResponse<ChatSummaryInfoVO> getChatSummary(@RequestParam("chatSummaryId") String chatSummaryId) {
        log.info("rpc getChatSummary start chatSummaryId:{}",chatSummaryId);
        return  CommonResponse.success(chatSummaryService.getChatSummary(chatSummaryId));
    }


    @GetMapping("/page")
    @ApiOperation(value = "列表页-沟通小结", httpMethod = "GET")
    public CommonResponse<PageResult<ChatSummaryInfoVO>> getChatSummaryPage(@RequestParam("pageSize") int pageSize, @RequestParam("currPage") int currPage) {
        log.info(" getChatSummaryList ");
        return CommonResponse.success(chatSummaryService.pageChatSummary( pageSize, currPage));
    }

    @GetMapping("/page-with-param")
    @ApiOperation(value = "获取某个医患私聊群下的沟通小结分页列表", httpMethod = "GET")
    public CommonResponse<PageResult<ChatSummaryInfoVO>> pageChatSummaryWithParam(@RequestParam("pageSize") int pageSize,
                                                                                 @RequestParam("currPage") int currPage,
                                                                                 @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                                                 @RequestParam("ucPatientId") Long ucPatientId) {
        log.info("pageChatSummaryWithParam ucDoctorId={},ucPatientId={}", ucDoctorId, ucPatientId);
        return CommonResponse.success(chatSummaryService.pageChatSummaryWithParam(pageSize, currPage, ucDoctorId, ucPatientId));
    }

    @GetMapping("/page-log")
    @ApiOperation(value = "分页查询-聊天小结-操作记录", httpMethod = "GET")
    public CommonResponse<PageResult<ChatSummaryLogVO>> getChatSummaryLog(@RequestParam("chatSummaryId") String chatSummaryId, @RequestParam("pageSize") int pageSize, @RequestParam("currPage") int currPage) {
        log.info("rpc getChatSummaryLog start chatSummaryId:{} ",chatSummaryId);
        return  CommonResponse.success(iChatSummaryLogService.getChatSummaryLog(chatSummaryId,pageSize,currPage));
    }

    @GetMapping(value = "/get-by-workOrderId")
    @ApiOperation(value = "通过工单ID获取沟通小结", httpMethod = "GET")
    public CommonResponse<List<ChatSummaryInfoVO>> getChatSummaryByWorkOrderId(@RequestParam("workOrderId") Long workOrderId) {
        log.info("rpc getChatSummaryByWorkOrderId start workOrderId:{}",workOrderId);
        return CommonResponse.success(chatSummaryService.getChatSummaryByWorkOrderId(workOrderId));
    }
}
