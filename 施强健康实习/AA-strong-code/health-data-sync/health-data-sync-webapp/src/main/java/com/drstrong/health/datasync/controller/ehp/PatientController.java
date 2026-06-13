package com.drstrong.health.datasync.controller.ehp;


import com.drstrong.health.datasync.model.requests.PatientDataRepairRequest;
import com.drstrong.health.datasync.service.ehp.PatientService;
import com.drstrong.health.product.model.response.result.ResultVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 * 病人基础信息-培培 前端控制器
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@RestController
@RequestMapping("/patient")
public class PatientController {

    @Resource
    PatientService patientService;


    /**
     * 患者实名认证后 age 为 null的数据修复
     * <p/> 详情: https://txnbzwmryle.feishu.cn/wiki/RhvtwGUcgiEYK2kRVgJcH5vsnyb?docs_banner_login=
     *
     * @author liuqiuyi
     * @date 2025/11/24 16:02
     */
    @PostMapping("/age-null/data-repair")
    public ResultVO<Void> dataRepair(@RequestBody PatientDataRepairRequest patientDataRepairRequest) {
//        patientService.dataRepair(patientDataRepairRequest);
        return ResultVO.success();
    }

    @PostMapping("/doctor-config/data-repair")
    public ResultVO<Void> doctorDataRepair(@RequestBody PatientDataRepairRequest patientDataRepairRequest) {
        patientService.doctorDataRepair(patientDataRepairRequest);
        return ResultVO.success();
    }
}

