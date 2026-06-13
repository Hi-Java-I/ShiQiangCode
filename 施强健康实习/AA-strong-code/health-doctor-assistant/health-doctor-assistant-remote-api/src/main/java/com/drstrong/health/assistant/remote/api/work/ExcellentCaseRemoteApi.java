package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.dto.ExcellentCaseListDTO;
import com.drstrong.health.assistant.model.dto.RepairExcellentCaseDTO;
import com.drstrong.health.assistant.model.response.ExcellentCaseRemoteVO;
import com.drstrong.health.assistant.model.response.ExcellentCaseVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/3 11:55
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/work-order-excellent-case/")
public interface ExcellentCaseRemoteApi {

    @PostMapping("/excellentCaseListByWorkOrderIds")
    List<ExcellentCaseVO> excellentCaseListByWorkOrderIds(@RequestBody List<Long> workOrderIds);

    @GetMapping("/detail")
    ExcellentCaseRemoteVO excellentCaseDetail(@RequestParam("excellentCaseId") Long excellentCaseId);

    @PostMapping("/list")
    PageResult<ExcellentCaseVO> excellentCaseList(@RequestBody ExcellentCaseListDTO excellentCaseListDTO);

    @PostMapping("/repairExcellentBdInfo")
    Result<Void> repairExcellentBdInfo(@RequestBody RepairExcellentCaseDTO excellentCaseListDTO);
}
