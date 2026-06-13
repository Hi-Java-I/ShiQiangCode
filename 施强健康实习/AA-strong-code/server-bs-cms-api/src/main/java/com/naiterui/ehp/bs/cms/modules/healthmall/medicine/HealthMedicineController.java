package com.naiterui.ehp.bs.cms.modules.healthmall.medicine;


import com.drstrong.health.product.model.request.medicine.AddOrUpdateHealthMedicineRequest;
import com.drstrong.health.product.model.request.medicine.HealthMedicineDynamicAttributeVO;
import com.drstrong.health.product.model.response.medicine.HealthMedicineInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.medicine.HealthMedicineRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@Api(tags = "健康药品")
@RequestMapping("/product/health/medicine")
public class HealthMedicineController {

    @Autowired
    private HealthMedicineRemoteApi healthMedicineRemoteApi;

    @ApiOperation("保存/更新健康药品信息")
    @PostMapping("/save-or-update")
    @PreAuthorize("hasPermission(authenticated,'product:health:medicine:update')")
    public ResultVO<Long> saveOrUpdateMedicine(@RequestBody @Valid AddOrUpdateHealthMedicineRequest request) {
        JwtUser user = UserUtils.getUser();
        request.setOperatorId(user.getId());
        request.setOperatorName(user.getUsername());
        return healthMedicineRemoteApi.saveOrUpdateMedicine(request);
    }

    @ApiOperation("健康药品详情信息")
    @GetMapping("/deltail")
    @PreAuthorize("hasPermission(authenticated,'product:health:medicine:deltail')")
    public ResultVO<HealthMedicineInfoVO> queryMedicineDetailInfo(@RequestParam("medicineCode") String medicineCode) {
        return healthMedicineRemoteApi.getDetailInfo(medicineCode);
    }

    @ApiOperation("健康药品动态属性列表")
    @GetMapping("/dynamic/attributeList")
    @PreAuthorize("hasPermission(authenticated,'product:health:medicine:attributeList')")
    public ResultVO<List<HealthMedicineDynamicAttributeVO>> getHealthMedicineDynamicAttributeList(@RequestParam("categoryId") Long categoryId) {
        return healthMedicineRemoteApi.getHealthMedicineDynamicAttributeList(categoryId);
    }

    @ApiOperation("操作日志详情")
    @GetMapping({"/log/detail"})
    @PreAuthorize("hasPermission(authenticated,'product:health:medicine:logDeltail')")
    public ResultVO<HealthMedicineInfoVO> queryMedicineSpecInfoPage(@RequestParam("medicineCode") String medicineCode, @RequestParam("logId") String logId) {
        return healthMedicineRemoteApi.queryMedicineOperationLogDetail(medicineCode, logId);
    }

}
