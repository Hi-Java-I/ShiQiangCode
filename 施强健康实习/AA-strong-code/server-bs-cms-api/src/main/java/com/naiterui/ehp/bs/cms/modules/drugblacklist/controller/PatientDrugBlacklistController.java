package com.naiterui.ehp.bs.cms.modules.drugblacklist.controller;


import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.product.model.dto.patient.MedicineDTO;
import com.drstrong.health.product.model.request.patient.PmsPatientSpuBlacklistRequest;
import com.drstrong.health.product.model.response.patient.PmsPatientSpuBlacklistResponse;
import com.drstrong.health.product.remote.api.patient.PmsPatientSpuBlacklistRemoteApi;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.dto.PatientDrugBlacklistDTO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.dto.PatientDrugBlacklistSearchDTO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.service.IPatientDrugBlacklistService;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.vo.PatientDrugBlacklistVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zws
 * 患者药品黑名单相关
 */
@Slf4j
@Api(tags = "患者药品黑名单相关")
@Validated
@RestController
@RequestMapping("/patient/drug/blacklist")
public class PatientDrugBlacklistController {

    @Resource
    private PmsPatientSpuBlacklistRemoteApi pmsPatientSpuBlacklistRemoteApi;

    @Autowired
    private IPatientDrugBlacklistService patientDrugBlacklistService;

    @ApiOperation("新增")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:save')")
    public Result<Void> savePatientDrugBlacklist(@RequestBody @Valid PatientDrugBlacklistDTO patientDrugBlacklistDTO) {
        log.info("药品黑名单新增参数：{}", patientDrugBlacklistDTO);
        patientDrugBlacklistService.savePatientDrugBlacklist(patientDrugBlacklistDTO);
        return Result.success();
    }

    @ApiOperation("修改")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:update')")
    public Result<Void> updatePatientDrugBlacklist(@RequestBody @Valid PatientDrugBlacklistDTO patientDrugBlacklistDTO) {
        log.info("药品黑名单修改参数：{}", patientDrugBlacklistDTO);
        patientDrugBlacklistService.updatePatientDrugBlacklist(patientDrugBlacklistDTO);
        return Result.success();
    }

    @GetMapping("/delete")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:delete')")
    public Result<Void> patientDrugBlacklistDelete(@RequestParam @NotNull(message = "患者药品黑名单id为空") Long id) {
        log.info("药品黑名单删除id：{}", id);
        patientDrugBlacklistService.patientDrugBlacklistDelete(id);
        return Result.success();
    }

    @PostMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:list')")
    public Result<PageResult<PatientDrugBlacklistVO>> patientDrugBlacklistPageList(@RequestBody @Valid PatientDrugBlacklistSearchDTO patientDrugBlacklistSearchDTO) {
        log.info("药品黑名单查询：{}", patientDrugBlacklistSearchDTO);
        return Result.success(patientDrugBlacklistService.patientDrugBlacklistPageList(patientDrugBlacklistSearchDTO));
    }

    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:detail')")
    public Result<PatientDrugBlacklistVO> patientDrugBlacklistDetail(@RequestParam @NotNull(message = "患者药品黑名单id为空") Long id) {
        log.info("药品黑名单详情id：{}", id);
        return Result.success(patientDrugBlacklistService.patientDrugBlacklistDetail(id));
    }

    /**
     * 查询黑名单列表
     *
     * @param pmsPatientSpuBlacklistRequest
     * @return
     */
    @PostMapping("/v2/list")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:list')")
    public Result<PageResult<PmsPatientSpuBlacklistResponse>> patientDrugBlacklistPageListV2(@RequestBody PmsPatientSpuBlacklistRequest pmsPatientSpuBlacklistRequest) {
        log.info("药品黑名单查询：{}", JSONObject.toJSONString(pmsPatientSpuBlacklistRequest));
        return Result.success(pmsPatientSpuBlacklistRemoteApi.queryPatientSpuBlacklist(pmsPatientSpuBlacklistRequest));
    }

    /**
     * 新增或修改
     *
     * @param pmsPatientSpuBlacklistRequest
     * @return
     * @throws Exception
     */
    @PostMapping("/v2/saveOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:save')")
    public Result<Void> savePatientDrugBlacklistV2(@RequestBody PmsPatientSpuBlacklistRequest pmsPatientSpuBlacklistRequest) throws Exception {
        log.info("药品黑名单新增参数：{}", JSONObject.toJSONString(pmsPatientSpuBlacklistRequest));
        return pmsPatientSpuBlacklistRemoteApi.saveOrUpdatePatientSpuBlacklist(pmsPatientSpuBlacklistRequest);
    }

    /**
     * 查询药品详情
     *
     * @param productCodeOrName
     * @return
     */
    @GetMapping("/v2/spu/detail")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:save')")
    public Result<List<MedicineDTO>> patientDrugBlacklistDetailV2(@RequestParam("productCodeOrName") @NotBlank String productCodeOrName) {
        log.info("查询药品信息：{}", productCodeOrName);
        return Result.success(pmsPatientSpuBlacklistRemoteApi.getProductDetail(productCodeOrName));
    }

    /**
     * 删除黑名单
     *
     * @param pmsPatientSpuBlacklistRequest
     * @return
     */
    @PostMapping("/v2/delete")
    @PreAuthorize("hasPermission(authenticated,'patient:drugblacklist:delete')")
    public Result<Void> patientDrugBlacklistDeleteV2(@RequestBody PmsPatientSpuBlacklistRequest pmsPatientSpuBlacklistRequest) {
        log.info("药品黑名单删除id：{}", pmsPatientSpuBlacklistRequest);
        return pmsPatientSpuBlacklistRemoteApi.deletePatientSpuBlacklist(pmsPatientSpuBlacklistRequest);
    }
}
