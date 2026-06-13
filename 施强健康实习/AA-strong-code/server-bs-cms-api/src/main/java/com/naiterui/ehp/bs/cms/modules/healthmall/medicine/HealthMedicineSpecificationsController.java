package com.naiterui.ehp.bs.cms.modules.healthmall.medicine;

import com.drstrong.health.product.model.request.medicine.AddOrUpdateHealthMedicineSpecRequest;
import com.drstrong.health.product.model.request.medicine.HealthMedicineSpecRequest;
import com.drstrong.health.product.model.response.medicine.HealthMedicineSimpleInfoVO;
import com.drstrong.health.product.model.response.medicine.HealthMedicineSpecInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.HealthMedicineSpecificationsRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @author huangpeng
 * @description HealthMedicineSpecificationsController
 * @since 2023/10/11
 */
@RestController
@RequestMapping("/medicine/health/spec")
public class HealthMedicineSpecificationsController {

    @Autowired
    private HealthMedicineSpecificationsRemoteApi healthMedicineSpecificationsRemoteApi;

    @ApiOperation("保存/修改规格")
    @PreAuthorize("hasPermission(authenticated,'product:health:medicine:spec:update')")
    @PostMapping({"/save-or-update"})
    public ResultVO<Void> saveOrUpdateMedicineSpec(@RequestBody @Valid AddOrUpdateHealthMedicineSpecRequest addOrUpdateHealthMedicineSpecRequest) {
        JwtUser user = UserUtils.getUser();
        addOrUpdateHealthMedicineSpecRequest.setOperatorId(user.getId());
        addOrUpdateHealthMedicineSpecRequest.setOperatorName(user.getUsername());
        return healthMedicineSpecificationsRemoteApi.saveOrUpdateMedicineSpec(addOrUpdateHealthMedicineSpecRequest);
    }

    @ApiOperation("规格分页")
    @PreAuthorize("hasPermission(authenticated,'product:health:medicine:spec:pageQuery')")
    @PostMapping("/pageQuery")
    public ResultVO<HealthMedicineSimpleInfoVO> queryMedicineSpecInfoPage(@RequestBody HealthMedicineSpecRequest medicineRequest) {
        return healthMedicineSpecificationsRemoteApi.queryMedicineSpecInfoPage(medicineRequest);
    }

    @ApiOperation("规格详情")
    @PreAuthorize("hasPermission(authenticated,'product:health:medicine:spec:detail')")
    @GetMapping("/detail")
    public ResultVO<HealthMedicineSpecInfoVO> queryMedicineSpecInfo(@RequestParam("specCode") String specCode) {
        return healthMedicineSpecificationsRemoteApi.queryMedicineSpecInfo(specCode);
    }

    @ApiOperation("操作日志详情")
    @PreAuthorize("hasPermission(authenticated,'product:health:spec:logDeltail')")
    @GetMapping({"/log/detail"})
    public ResultVO<HealthMedicineSpecInfoVO> queryMedicineOperationLogDetail(@RequestParam("specCode") String specCode, @RequestParam("logId") String logId){
        return healthMedicineSpecificationsRemoteApi.queryMedicineOperationLogDetail(specCode, logId);
    }
}
