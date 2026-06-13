package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceMedicationPolicyResponse;
import com.naiterui.ehp.bs.recommend.service.facade.PrescriptionInstanceMedicationPolicyFacade;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * 处方政策信息的 内部接口
 *
 * @author liuqiuyi
 * @date 2024/10/12 11:25
 */
@Api(tags = "处方政策信息的 内部接口")
@RestController
@Slf4j
@RequestMapping("/inner/recommend/instance-medication-policy")
public class InnerPrescriptionInstanceMedicationPolicyController {
    @Resource
    PrescriptionInstanceMedicationPolicyFacade prescriptionInstanceMedicationPolicyFacade;

    @PostMapping("/list-by-instanceSn")
    public Result<List<PrescriptionInstanceMedicationPolicyResponse>> getPolicyListByInstanceSnList(@RequestBody Set<String> instanceSnList) {
        List<PrescriptionInstanceMedicationPolicyResponse> policyListByInstanceSnList = prescriptionInstanceMedicationPolicyFacade.getPolicyListByInstanceSnList(instanceSnList);
        return Result.success(policyListByInstanceSnList);
    }
}
