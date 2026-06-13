package com.drstrong.health.cure.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.cure.service.IDrConsultChargeGlobalService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 医生资费全局设置表 前端控制器
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-07-17
 */
@RestController
@RequestMapping("/cure/dr-consult-charge-global")
public class DrConsultChargeGlobalController {

    @Resource
    private IDrConsultChargeGlobalService drConsultChargeGlobalService;
    @PostMapping("/setByConsultChargeGlobalVO")
    @ApiOperation(value = "设置诊费信息", httpMethod = "POST")
    public Result<Integer> setByConsultChargeGlobalVO(@RequestBody ConsultChargeGlobalVO chargeGlobalVO) {
        return Result.success(drConsultChargeGlobalService.setByConsultChargeGlobalVO(chargeGlobalVO));
    }

    @PostMapping("/selectById")
    @ApiOperation(value = "通过uc doctor id / doctor id 查询", httpMethod = "POST")
    public Result<ConsultChargeGlobalVO> selectById(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId,@RequestParam(value = "doctorId",required = false) Long doctorId) {
        return Result.success(drConsultChargeGlobalService.selectById(ucDoctorId,doctorId));
    }

    @PostMapping("/selectByIds")
    @ApiOperation(value = "通过uc doctor ids / doctor ids 查询", httpMethod = "POST")
    public Result<List<ConsultChargeGlobalVO>> selectByIds(@RequestBody ConsultChargeGlobalVO chargeGlobalVO) {
        return Result.success(drConsultChargeGlobalService.selectByIds(chargeGlobalVO.getUcDoctorIds(),chargeGlobalVO.getDoctorIds()));
    }

    @PostMapping("/checkFirstConsult")
    @ApiOperation(value = "是否是首诊免费", httpMethod = "POST")
    public Result<Integer> checkFirstConsult(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam(value = "consultId",required = false) Long consultId) {
        return Result.success(drConsultChargeGlobalService.checkFirstConsult(ucDoctorId, ucPatientId, consultId)?1:0);
    }

    /**
     * 此处存在引用
     * @see com.naiterui.ehp.bs.doctor.service.impl.IndexServiceImpl#getIndexBaseInfo
     */
    @PostMapping("/saveIfNotExist")
    @ApiOperation(value = "保存如果不存在则新增", httpMethod = "POST")
    public Result<Integer> saveIfNotExist(@RequestBody ConsultChargeGlobalVO chargeGlobalVO) {
        return Result.success(drConsultChargeGlobalService.saveIfNotExist(chargeGlobalVO));
    }

}
