package com.drstrong.health.assistant.controller.inner;

import com.drstrong.health.assistant.model.dto.ExcellentCaseListDTO;
import com.drstrong.health.assistant.model.dto.RepairExcellentCaseDTO;
import com.drstrong.health.assistant.model.response.ExcellentCaseRemoteVO;
import com.drstrong.health.assistant.model.response.ExcellentCaseVO;
import com.drstrong.health.assistant.remote.api.work.ExcellentCaseRemoteApi;
import com.drstrong.health.assistant.service.IWorkOrderExcellentCaseService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/3 11:54
 */
@RestController
@RequestMapping("/inner/work-order-excellent-case")
@Slf4j
public class InnerExcellentCaseController implements ExcellentCaseRemoteApi {
    @Resource
    private IWorkOrderExcellentCaseService workOrderExcellentCaseService;

    @Override
    public List<ExcellentCaseVO> excellentCaseListByWorkOrderIds(List<Long> workOrderIds) {
        return workOrderExcellentCaseService.excellentCaseListByWorkOrderIds(workOrderIds);
    }

    @Override
    public ExcellentCaseRemoteVO excellentCaseDetail(Long excellentCaseId) {
        return workOrderExcellentCaseService.getExcellentCaseDetailRemote(excellentCaseId);
    }

    @Override
    public PageResult<ExcellentCaseVO> excellentCaseList(@RequestBody ExcellentCaseListDTO excellentCaseListDTO) {
        return workOrderExcellentCaseService.innerExcellentCasePage(excellentCaseListDTO);
    }

    @Override
    public Result<Void> repairExcellentBdInfo(RepairExcellentCaseDTO repairExcellentCaseDTO) {
        workOrderExcellentCaseService.repairExcellentBdInfo(repairExcellentCaseDTO);
        return Result.success();
    }
}
