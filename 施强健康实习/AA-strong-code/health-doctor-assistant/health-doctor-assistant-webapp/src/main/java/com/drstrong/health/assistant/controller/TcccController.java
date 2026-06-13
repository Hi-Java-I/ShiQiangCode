package com.drstrong.health.assistant.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.response.StatusVO;
import com.drstrong.health.message.remote.api.tccc.TcccCdrApi;
import com.drstrong.health.message.remote.api.tccc.TcccServiceApi;
import com.drstrong.health.message.tccc.request.CallRecordQueryRequest;
import com.drstrong.health.message.tccc.request.CallRecordSaveRequest;
import com.drstrong.health.message.tccc.request.CdrMattersSaveRequest;
import com.drstrong.health.message.tccc.response.CallerInfoVO;
import com.drstrong.health.message.tccc.response.CdrQueryVO;
import com.drstrong.health.message.tccc.response.SimpleCdrVO;
import com.drstrong.health.message.tccc.response.SkillGroupVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/8
 */
@RestController
@RequestMapping("/tccc")
public class TcccController {

    @Autowired
    private TcccServiceApi tcccServiceApi;

    @Autowired
    private TcccCdrApi tcccCdrApi;

    @Value("${permission.userIds}")
    private String userIds;

    @Value("${doctor.assistant.matters.doc}")
    private String docMatters;

    @Value("${doctor.assistant.matters.pat}")
    private String patMatters;

    @Value("${doctor.assistant.matters.bd}")
    private String bdMatters;
    @ApiOperation("创建 SDK 登录 Token")
    @PostMapping("/create/sdk/login/token")
    public Result<String> createSDKLoginToken() {
        return tcccServiceApi.createSDKLoginToken();
    }


    @ApiOperation("获取 技能组ID")
    @PostMapping("/record-save-before-call")
    public Result<SkillGroupVO> recordSaveBeforeCall(@Valid @RequestBody CallRecordSaveRequest callRecordSaveRequest) {
        return tcccCdrApi.recordSaveBeforeCall(callRecordSaveRequest);
    }

    @ApiOperation("分页查询通话记录")
    @PostMapping("/page-query")
    public Result<PageResult<CdrQueryVO>> pageQueryCdr(@Valid @RequestBody CallRecordQueryRequest callRecordQueryRequest) {
        return tcccCdrApi.pageQueryCdr(callRecordQueryRequest, userIds);
    }

    @GetMapping("/query-user")
    @ApiOperation("获取所有健管/BD")
    public Result<List<String>> queryUser(@RequestParam("accountType") Integer accountType) {
        return tcccCdrApi.queryUser(accountType);
    }

    @GetMapping("/processed")
    @ApiOperation("已处理通话记录")
    public Result<StatusVO> processed(@RequestParam("cdrId") Integer cdrId) {
        return tcccCdrApi.processed(cdrId);
    }

    @GetMapping("/get-work-order-list")
    @ApiOperation("获取呼叫人对应工单")
    public Result<List<Long>> getWorkOrderList(@RequestParam("phone") String phone) {
        return tcccCdrApi.getWorkOrderList(phone);
    }

    @GetMapping("/get-caller-info")
    @ApiOperation("获取呼叫人信息")
    public Result<CallerInfoVO> getCalleeInfo(@RequestParam("phone") String phone) {
        return tcccCdrApi.getCalleeInfo(phone);
    }

    @GetMapping("/get-cdr-list")
    @ApiOperation("获取通话记录")
    public Result<List<SimpleCdrVO>> getCdrList(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId,
                                                @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                @RequestParam(value = "ucAssistantId", required = false) Long ucAssistantId) {
        return tcccCdrApi.getCdrList(ucPatientId,ucDoctorId,ucAssistantId);
    }

    @GetMapping("/un-processed-count")
    @ApiOperation("未处理通话记录数量")
    public Result<Integer> unProcessedCount() {
        return tcccCdrApi.unProcessedCount(userIds);
    }

    @GetMapping("/register-or-not")
    @ApiOperation("用户是否注册到tccc")
    public Result<Boolean> registerOrNot(@RequestParam("ucUserId") Long ucUserId){
        return tcccServiceApi.registerOrNot(ucUserId);
    }

    @PostMapping("/update-cdr-matters")
    @ApiOperation("更新服务事项")
    public Result<Void> updateCdrMatters(@Valid @RequestBody CdrMattersSaveRequest cdrMattersSaveRequest){
        return tcccCdrApi.updateCdrMatters(cdrMattersSaveRequest);
    }

    @GetMapping("/getMattersList")
    @ApiOperation("获取服务事项列表")
    @Validated
    public Result<List<Map<String, String>>> getMattersList(@RequestParam("role") @NotNull Integer role){
        String matters = getMattersByRole(role);
        if (matters == null) {
            return Result.success();
        }
        List<Map<String, String>> resultList = Arrays.stream(matters.split(","))
                .map(item -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("value", item);
                    map.put("label", item);
                    return map;
                })
                .collect(Collectors.toList());
        return Result.success(resultList);
    }

    private String getMattersByRole(Integer role) {
        switch (role) {
            case 1:
                return patMatters;
            case 2:
                return docMatters;
            case 3:
                return bdMatters;
            default:
                return null;
        }
    }
}
