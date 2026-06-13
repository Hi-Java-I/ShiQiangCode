package com.naiterui.ehp.bs.doctor.controller.workbench;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.reponse.workbench.DoctorConsultationResponse;
import com.naiterui.ehp.bs.doctor.request.workbench.DoctorConsultationRequest;
import com.naiterui.ehp.bs.facade.stat.DoctorConsultationFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author chengliangliang
 */
@Api(tags = "BD工作台-医生出诊详情")
@RestController
@RequestMapping("/doctor/doctorConsultStat/")
@Slf4j
public class DoctorConsultationController {

    @Resource
    private DoctorConsultationFacade doctorConsultationFacade;

    @ApiOperation("根据条件获取医生对应的出诊统计信息")
    @PostMapping("list")
    @ResponseBody
    public Result<List<DoctorConsultationResponse>> getDoctorConsultationStatList(@RequestBody @Valid DoctorConsultationRequest doctorConsultationRequest) {
        List<DoctorConsultationResponse> doctorConsultationList = doctorConsultationFacade.getDoctorConsultationPageList(doctorConsultationRequest, UserUtil.getUserId());
        return Result.success(doctorConsultationList);
    }
}
