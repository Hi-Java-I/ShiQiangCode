package com.naiterui.ehp.bs.patient.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.naiterui.ehp.bs.patient.service.BacklogService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/8/12 19:42
 * @ClassName: InnerPatientBacklogController
 * @Description : 患者待办内部接口
 */
@Slf4j
@RestController
@RequestMapping("/inner/patient/backlog")
public class InnerPatientBacklogController {

    @Resource
    private BacklogService backlogService;

    @ApiOperation("获取患者待办List")
    @PostMapping("/queryPatientBacklogList")
    public Result<List<PatientBacklogVO>> queryPatientBacklogList(@RequestBody QueryPatientBacklogReq queryPatientBacklogReq) {
        return Result.success(backlogService.queryPatientBacklogList(queryPatientBacklogReq));
    }
}
