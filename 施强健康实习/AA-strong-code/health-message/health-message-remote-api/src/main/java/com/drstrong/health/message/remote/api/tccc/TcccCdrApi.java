package com.drstrong.health.message.remote.api.tccc;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.response.StatusVO;
import com.drstrong.health.message.tccc.request.*;
import com.drstrong.health.message.tccc.response.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lx
 * @date 2023/2/6 14:39
 */
@FeignClient(name = "health-message", path = "/cdr")
public interface TcccCdrApi {

    @PostMapping("/page")
    Result<PageResult<CdrVO>> pageCdr(@Valid @RequestBody CdrQueryRequest cdrQueryRequest);

    @PostMapping("/page-query")
    Result<PageResult<CdrQueryVO>> pageQueryCdr(@Valid @RequestBody CallRecordQueryRequest callRecordQueryRequest, @RequestParam(value = "userIds", required = false) String userIds);

    @PostMapping("/list")
    Result<List<CdrVO>> list(@Valid @RequestBody CdrQueryRequest cdrQueryRequest);

    @PostMapping("/data/list")
    Result<List<CdrExportVO>> dataList(@Valid @RequestBody CdrDataExportRequest cdrDataExportRequest);

    @GetMapping("/query-user")
    Result<List<String>> queryUser(@RequestParam("accountType") Integer accountType);

    @GetMapping("/processed")
    Result<StatusVO> processed(@RequestParam("cdrId") Integer cdrId);

    @PostMapping("/record-save-before-call")
    Result<SkillGroupVO> recordSaveBeforeCall(@Valid @RequestBody CallRecordSaveRequest callRecordSaveRequest);

    @GetMapping("/get-work-order-list")
    Result<List<Long>> getWorkOrderList(@RequestParam("phone") String phone);

    @GetMapping("/get-caller-info")
    Result<CallerInfoVO> getCalleeInfo(@RequestParam("phone") String phone);

    @GetMapping("/get-cdr-list")
    Result<List<SimpleCdrVO>> getCdrList(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId,@RequestParam(value = "prePatientId", required = false) Long prePatientId, @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId, @RequestParam(value = "ucAssistantId", required = false) Long ucAssistantId);

    @GetMapping("/get-summary-cdr")
    Result<CrdCallerVo> getSummaryCdr(@RequestParam("cdrId") Long cdrId);

    @GetMapping("/un-processed-count")
    Result<Integer> unProcessedCount(@RequestParam(value = "userIds", required = false) String userIds);

    @GetMapping("/tccc-end-status/all")
    Result<List<StatusVO>> getTaxStatusEnum();

    @PostMapping("/update-cdr-matters")
    Result<Void> updateCdrMatters(@Valid @RequestBody  CdrMattersSaveRequest cdrMattersSaveRequest);

    @PostMapping("/update")
    Result<Boolean> updateCdr(@Valid @RequestBody CdrUpdateRequest cdrUpdateRequest);

    @GetMapping(value = "/get-by-id")
    Result<CdrVO> getCdrById(@RequestParam("cdrId") Long cdrId);

    @PostMapping("/get-last-active-time")
    Result<Map<String, Date>> getLastActiveTime(@RequestBody List<Long> patientIds);
}
