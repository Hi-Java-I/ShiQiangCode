package com.drstrong.health.message.tccc.controller;


import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.CallAiChatSummaryCreateMqMsg;
import com.drstrong.health.message.model.response.StatusVO;
import com.drstrong.health.message.tccc.enums.CdrEndStatusEnum;
import com.drstrong.health.message.tccc.request.*;
import com.drstrong.health.message.tccc.response.*;
import com.drstrong.health.message.tccc.service.ICallDetailRecordService;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 通话记录 前端控制器
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
@RestController
@RequestMapping("/cdr")
@Slf4j
public class CallDetailRecordController {
    @Autowired
    private ICallDetailRecordService callDetailRecordService;

    /**
     * 客户端拨打电话前，先保存通话记录业务信息，并返回唤醒小程序拨打电话路径
     *
     * @param cdrSaveRequest cdr保存请求
     * @return {@link Result}<{@link CdrSaveVO}>
     */
    @PostMapping("/save-before-call")
    public Result<CdrSaveVO> saveBeforeCall(@Valid @RequestBody CdrSaveRequest cdrSaveRequest) {
        log.info("tccc cdr save-before-call, param:{}", cdrSaveRequest);
        return callDetailRecordService.saveBeforeCall(cdrSaveRequest);
    }

    /**
     * 医生助手拨打电话前，先保存通话记录业务信息，并返回对应技能组ID
     *
     * @param callRecordSaveRequest cdr保存请求
     * @return {@link Result}<{@link SkillGroupVO}>
     */
    @PostMapping("/record-save-before-call")
    public Result<SkillGroupVO> recordSaveBeforeCall(@Valid @RequestBody CallRecordSaveRequest callRecordSaveRequest) {
        log.info("tccc cdr record-save-before-call, param:{}", callRecordSaveRequest);
        return callDetailRecordService.recordSaveBeforeCall(callRecordSaveRequest);
    }

    /**
     * 分页查询通话记录
     *
     * @param cdrQueryRequest cdr查询请求
     * @return {@link Result}<{@link PageResult}<{@link CdrVO}>>
     */
    @PostMapping("/page")
    public Result<PageResult<CdrVO>> pageCdr(@Valid @RequestBody CdrQueryRequest cdrQueryRequest) {
        log.info("tccc cdr pageCdr, param:{}", cdrQueryRequest);
        return callDetailRecordService.pageCdr(cdrQueryRequest);
    }


    /**
     * 分页查询通话记录
     *
     * @param callRecordQueryRequest cdr查询请求
     * @param userIds                特殊权限账号
     * @return {@link Result}<{@link PageResult}<{@link CdrQueryVO}>>
     */
    @PostMapping("/page-query")
    public Result<PageResult<CdrQueryVO>> pageQueryCdr(@Valid @RequestBody CallRecordQueryRequest callRecordQueryRequest, @RequestParam(value = "userIds", required = false) String userIds) {
        log.info("tccc cdr pageQueryCdr, param:{} , userIds:{}", callRecordQueryRequest, userIds);
        return callDetailRecordService.pageQueryCdr(callRecordQueryRequest, userIds);
    }

    @PostMapping("/list")
    public Result<List<CdrVO>> list(@Valid @RequestBody CdrQueryRequest cdrQueryRequest) {
        log.info("tccc cdr listCdr, param:{}", cdrQueryRequest);
        return callDetailRecordService.listCdr(cdrQueryRequest);
    }


    @PostMapping("/data/list")
    public Result<List<CdrExportVO>> dataList(@Valid @RequestBody CdrDataExportRequest cdrDataExportRequest){
        log.info("tccc cdr dataList, param:{}", cdrDataExportRequest);
        return Result.success(callDetailRecordService.dataList(cdrDataExportRequest));
    }

    /**
     * 统计当前销售bd通话总时长
     *
     * @param
     * @return {@link Result}<{@link TotalCallDurationVO}>
     */
    @GetMapping("/assistant/statis-total")
    public Result<TotalCallDurationVO> statisticsAssistantTotalCallDuration() {
        return callDetailRecordService.statisticsAssistantTotalCallDuration();
    }

    /**
     * 按月分组统计当前销售通话记录
     *
     * @param pageRequest 页面请求
     * @return {@link Result}<{@link CdrGroupVO}>
     */
    @PostMapping("/assistant/group-statis-by-month")
    public Result<PageResult<CdrGroupVO>> groupStatisticsAssistantByMonth(@Valid @RequestBody PageRequest pageRequest) {
        return callDetailRecordService.groupStatisticsAssistantByMonth(pageRequest);
    }

    @GetMapping("/tccc-end-status/all")
    @ApiOperation("获取会话结束状态枚举")
    public Result<List<StatusVO>> getTaxStatusEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(CdrEndStatusEnum.values().length);
        for (CdrEndStatusEnum cdrEndStatusEnum : CdrEndStatusEnum.values()) {
            statusVOList.add(new StatusVO(cdrEndStatusEnum.getCode(), cdrEndStatusEnum.getDesc()));
        }
        return Result.success(statusVOList);
    }

    @GetMapping("/query-user")
    @ApiOperation("获取所有健管/BD")
    public Result<List<String>> queryUser(@RequestParam("accountType") Integer accountType) {
        return Result.success(callDetailRecordService.queryUser(accountType));
    }

    @GetMapping("/processed")
    @ApiOperation("已处理通话记录")
    public Result<StatusVO> processed(@RequestParam("cdrId") Integer cdrId) {
       return Result.success(callDetailRecordService.processed(cdrId));
    }

    @GetMapping("/un-processed-count")
    @ApiOperation("未处理通话记录数量")
    public Result<Integer> unProcessedCount(@RequestParam(value = "userIds", required = false) String userIds) {
        return Result.success(callDetailRecordService.unProcessedCount(userIds));
    }

    @GetMapping("/get-work-order-list")
    @ApiOperation("获取呼叫人对应工单")
    public Result<List<Long>> getWorkOrderList(@RequestParam("phone") String phone) {
        return Result.success(callDetailRecordService.getWorkOrderList(phone));
    }

    @GetMapping("/get-caller-info")
    @ApiOperation("获取呼叫人信息")
    public Result<CallerInfoVO> getCalleeInfo(@RequestParam("phone") String phone) {
        return Result.success(callDetailRecordService.getCalleeInfo(phone));
    }

    @GetMapping("/get-cdr-list")
    @ApiOperation("获取通话记录")
    public Result<List<SimpleCdrVO>> getCdrList(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId,
                                                @RequestParam(value = "prePatientId", required = false) Long prePatientId,
                                                @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                @RequestParam(value = "ucAssistantId", required = false) Long ucAssistantId) {
        return Result.success(callDetailRecordService.getCdrList(ucPatientId,prePatientId,ucDoctorId,ucAssistantId));
    }

    @GetMapping("/get-summary-cdr")
    @ApiOperation("获取小结通话记录")
    public Result<CrdCallerVo> getSummaryCdr(@RequestParam("cdrId") Long cdrId) {
        return Result.success(callDetailRecordService.getSummaryCdr(cdrId));
    }

    @PostMapping("/update-cdr-matters")
    @ApiOperation("新增服务事项")
    public Result<Void> updateCdrMatters(@Valid @RequestBody CdrMattersSaveRequest cdrMattersSaveRequest){
        return callDetailRecordService.updateCdrMatters(cdrMattersSaveRequest);
    }

    @GetMapping("/checkBdAndPatientCall")
    @ApiOperation("判断BD和患者是否拨打过电话")
    public Result<String> checkBdAndPatientCall(@RequestParam("bdUserId") Long bdUserId,
                                                @RequestParam("patientId") Long patientId) {
        return Result.success(callDetailRecordService.checkBdAndPatientCall(bdUserId, patientId));
    }


    @PostMapping("/update")
    @ApiOperation("更新通话记录")
    public Result<Boolean> updateCdr(@Valid @RequestBody CdrUpdateRequest cdrUpdateRequest) {
        return Result.success(callDetailRecordService.updateCdr(cdrUpdateRequest));
    }

    @GetMapping(value = "/get-by-id")
    @ApiOperation("通过id查询通话记录")
    public Result<CdrVO> getCdrById(@RequestParam("cdrId") Long cdrId) {
        return Result.success(callDetailRecordService.getCdrById(cdrId));
    }


    @PostMapping("/sendAiChatSummaryForCall")
    @ApiOperation("生成通话小结mq发放")
    public Result<Void> sendAiChatSummaryForCall(@RequestBody CallAiChatSummaryCreateMqMsg msg) {
        callDetailRecordService.sendAiChatSummaryForCall(msg);
        return Result.success();
    }

    @PostMapping("/get-last-active-time")
    @ApiOperation("获取健管通过患者池主动触达的最新时间")
    public Result<Map<String, Date>> getLastActiveTime(@RequestBody List<Long> patientIds) {
        return Result.success(callDetailRecordService.getLastActiveTime(patientIds));
    }

}
