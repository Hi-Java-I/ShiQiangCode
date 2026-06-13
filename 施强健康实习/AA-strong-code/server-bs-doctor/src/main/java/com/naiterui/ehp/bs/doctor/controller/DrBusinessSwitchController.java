package com.naiterui.ehp.bs.doctor.controller;


import com.drstrong.health.common.dto.doctor.DoctorBusinessSwitchDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.doctor.DoctorSwitchVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.service.DrBusinessSwitchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 医生业务开关表
 *
 * @author zzw
 * @date 2022-06-10 11:57:21
 */
@Api(value = "医生业务开关表", tags = {"医生业务开关表操作接口"})
@RestController
@RequestMapping("doctor/switch")
public class DrBusinessSwitchController {

    @Autowired
    private DrBusinessSwitchService drBusinessSwitchService;

    @ApiOperation(value = "药房备注默认开关操作")
    @ApiImplicitParams({@ApiImplicitParam(name = "ucDoctorId", value = "医生用户中心id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "switchStatus", value = "开光状态0:关,1:开", required = true, dataType = "int", paramType = "query")})
    @PostMapping("pharmacy-remark/operat")
    public CommonResponse<Boolean> operaPharmacyRemarkSwitch(Long ucDoctorId, Integer switchStatus) throws BusinessException {
        return CommonResponse.success(drBusinessSwitchService.updateDoctorBusinessSwitchStatus(ucDoctorId, DoctorConstants.DR_BUSINESS_PHARMACY_REMARK, switchStatus));
    }

    @ApiOperation(value = "药房备注开关状态")
    @ApiImplicitParams({@ApiImplicitParam(name = "ucDoctorId", value = "医生用户中心id", required = true, dataType = "long", paramType = "query")})
    @GetMapping("pharmacy-remark/status")
    public CommonResponse<Integer> getPharmacyRemarkStatus(Long ucDoctorId) throws BusinessException {
        return CommonResponse.success(drBusinessSwitchService.getPharmacyRemarkSwitchStatus(ucDoctorId));
    }

    @ApiOperation(value = "修改开关状态")
    @PostMapping("/updateSwitchStatus")
    public Result<Boolean> updateSwitchStatus(@RequestBody DoctorBusinessSwitchDTO dto) throws BusinessException {
        return Result.success(drBusinessSwitchService.updateDoctorBusinessSwitchStatus(UserUtil.getUserId(), dto.getSwitchType(), dto.getSwitchStatus()));
    }

    @ApiOperation(value = "获取医生开关")
    @GetMapping("/getDoctorBusinessSwitch")
    public Result<DoctorSwitchVO> getDoctorBusinessSwitch() {
        return Result.success(drBusinessSwitchService.getDoctorBusinessSwitch(UserUtil.getUserId()));
    }
}