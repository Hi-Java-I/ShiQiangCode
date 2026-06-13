package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital;

import cn.strong.common.base.Result;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.doctor.fegin.plus.CmsFeignPlus;
import com.naiterui.ehp.bs.doctor.reponse.CmsCityResponse;
import com.naiterui.ehp.bs.doctor.reponse.CmsHospitalResponse;
import com.naiterui.ehp.bs.doctor.reponse.TencentMapAddressInfo;
import com.naiterui.ehp.bs.doctor.request.CmsHospitalQuery;
import com.naiterui.ehp.bs.doctor.request.ModifyUnitRequest;
import com.naiterui.ehp.bs.doctor.request.TencentMapRequest;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.PhysicalHospitalService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 15:18
 */
@Slf4j
@RestController
@RequestMapping("/physical/hospital/config")
@Validated
public class PhysicalHospitalController {
    @Resource
    private CmsFeignPlus cmsFeignPlus;
    @Resource
    private PhysicalHospitalService physicalHospitalService;

    @GetMapping("/getUnitById")
    @ApiOperation(value = "获取实体医院详情")
    Result<CmsHospitalResponse> getHospitalById(@RequestParam(value = "unitId") Integer unitId) {
        CmsHospitalResponse hospitalById = physicalHospitalService.getHospitalById(unitId);
        return Result.ok(hospitalById);
    }

    @PostMapping("/saveOrUpdateHospital")
    @ApiOperation(value = "添加或修改医院")
    Result<Void> modifyUnit(@RequestBody ModifyUnitRequest request) {
        physicalHospitalService.saveOrUpdateHospital(request);
        return Result.ok();
    }

    @GetMapping("/getCity")
    @ApiOperation(value = "获取省市区")
    Result<List<CmsCityResponse>> getCity() {
        return Result.ok(cmsFeignPlus.getCity());
    }

    @GetMapping("/pageExistUnitByName")
    @ApiOperation(value = "分页查询实体医院")
    Result<PageResult<CmsHospitalResponse>> pageExistUnitByName(CmsHospitalQuery hospitalQuery) {
        return Result.ok(cmsFeignPlus.pageExistUnitByName(hospitalQuery));
    }

    @PostMapping("/getTencentMap")
    public Result<List<TencentMapAddressInfo>> getTencentMap(@RequestBody TencentMapRequest request) {
        return Result.ok(physicalHospitalService.getTencentMap(request));
    }

}
