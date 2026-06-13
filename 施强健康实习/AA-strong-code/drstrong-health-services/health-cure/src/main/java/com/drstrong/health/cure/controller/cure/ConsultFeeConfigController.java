package com.drstrong.health.cure.controller.cure;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.enums.cure.ConsultFeeConfigStatusEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.dto.cure.ConsultFeeConfigSaveDTO;
import com.drstrong.health.cure.facade.ConsultFeeConfigFacade;
import com.drstrong.health.cure.request.cure.SaveOrUpdateGlobalConsultFeeRequest;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import com.drstrong.health.cure.request.cure.UpdateGlobalConsultFeeRequest;
import com.drstrong.health.cure.response.cure.GlobalConsultFeeResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/10/29 16:58
 */
@Validated
@RestController
@RequestMapping("/cure/consult-fee")
@Api(tags = "医生诊费设置")
public class ConsultFeeConfigController {
    @Resource
    ConsultFeeConfigFacade consultFeeConfigFacade;

    @PostMapping("/global/save-update")
    @ApiOperation(value = "保存或者更新医生全局诊费", httpMethod = "POST")
    public Result<Void> saveOrUpdateGlobalConsultFee(@Valid @RequestBody SaveOrUpdateGlobalConsultFeeRequest saveOrUpdateGlobalConsultFeeRequest) {
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        saveOrUpdateGlobalConsultFeeRequest.setOperatorId(ucUserId);
        saveOrUpdateGlobalConsultFeeRequest.setOperatorRole(role);
        // 如果当前角色是医生
        if (ObjectUtil.equal(AccountTypeEnum.DOCTOR.getValue(), role)) {
            saveOrUpdateGlobalConsultFeeRequest.setUcDoctorId(ucUserId);
        }
        ConsultFeeConfigSaveDTO consultFeeConfigSaveDto = BeanUtil.copyProperties(saveOrUpdateGlobalConsultFeeRequest, ConsultFeeConfigSaveDTO.class);
        // 全局诊费患者id默认为0,且默认启用
        consultFeeConfigSaveDto.setUcPatientId(0L);
        consultFeeConfigSaveDto.setConfigStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode());
        // 设置服务类型为图文问诊
        consultFeeConfigSaveDto.setServiceType(saveOrUpdateGlobalConsultFeeRequest.getServiceType());
        if (ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue().equals(consultFeeConfigSaveDto.getServiceType())) {
            consultFeeConfigFacade.saveOrUpdatePhoneConsultFee(consultFeeConfigSaveDto);
        }else if (ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue().equals(consultFeeConfigSaveDto.getServiceType())){
            consultFeeConfigFacade.saveOrUpdateVideoConsultFee(consultFeeConfigSaveDto);
        }else {
            consultFeeConfigFacade.saveOrUpdateConsultFee(consultFeeConfigSaveDto);
        }
        return Result.success();
    }

    @PostMapping("/patient/save-update")
    @ApiOperation(value = "保存或者更新指定患者诊费", httpMethod = "POST")
    public Result<Void> saveOrUpdatePatientConsultFee(@Valid @RequestBody SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        saveOrUpdatePatientConsultFeeRequest.setOperatorId(ucUserId);
        saveOrUpdatePatientConsultFeeRequest.setOperatorRole(role);
        // 如果当前角色是医生
        if (ObjectUtil.equal(AccountTypeEnum.DOCTOR.getValue(), role)) {
            saveOrUpdatePatientConsultFeeRequest.setUcDoctorId(ucUserId);
        }
        // 如果没有传递服务类型就走图文问诊
        if (saveOrUpdatePatientConsultFeeRequest.getServiceType() == null) {
            saveOrUpdatePatientConsultFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        }
        consultFeeConfigFacade.listSaveOrUpdatePatientConsultFee(saveOrUpdatePatientConsultFeeRequest);
        return Result.success();
    }

    @PostMapping("/patient/delete")
    @ApiOperation(value = "删除指定患者图文咨询费", httpMethod = "POST")
    public Result<Void> deletePatientConsultFee(@RequestBody SaveOrUpdatePatientConsultFeeRequest deletePatientConsultFeeRequest) {
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        deletePatientConsultFeeRequest.setOperatorId(ucUserId);
        deletePatientConsultFeeRequest.setOperatorRole(role);
        // 如果当前角色是医生
        if (ObjectUtil.equal(AccountTypeEnum.DOCTOR.getValue(), role)) {
            deletePatientConsultFeeRequest.setUcDoctorId(ucUserId);
        }
        consultFeeConfigFacade.deletePatientConsultFee(deletePatientConsultFeeRequest);
        return Result.success();
    }

    @GetMapping("/global/query")
    @ApiOperation(value = "查询医生全局图文咨询费", httpMethod = "GET")
    public Result<List<GlobalConsultFeeResponse>> queryGlobalConsultFee(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId
            , @RequestParam(value = "serviceType", required = false)Integer serviceType) {
        Integer role = UserUtil.getRole();
        // 如果当前角色是医生
        if (ObjectUtil.equal(AccountTypeEnum.DOCTOR.getValue(), role)) {
            ucDoctorId = UserUtil.getUserId();
        }
        if (ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue().equals(serviceType)) {
            // 电话问诊
            return Result.success(consultFeeConfigFacade.queryGlobalPhoneConsultFee(ucDoctorId, null));
        } else if (ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue().equals(serviceType)){
            // 视频问诊
            return Result.success(consultFeeConfigFacade.queryGlobalVideoConsultFee(ucDoctorId, null));
        } else {
            // 图文问诊
            return Result.success(consultFeeConfigFacade.queryGlobalConsultFee(ucDoctorId, null));
        }
    }

    /**
     * 修改医生全局图文咨询费的启用状态
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:06
     */
    @PostMapping("/global/update-status")
    @ApiOperation(value = "修改医生全局图文咨询费的启用状态", httpMethod = "POST")
    public Result<Void> updateGlobalConsultFeeStatus(@Valid @RequestBody UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        updateGlobalConsultFeeRequest.setOperatorId(ucUserId);
        updateGlobalConsultFeeRequest.setOperatorRole(role);
        consultFeeConfigFacade.updateGlobalConsultFeeStatus(updateGlobalConsultFeeRequest);
        return Result.success();
    }

    /**
     * 删除医生全局图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:22
     */
    @PostMapping("/global/delete")
    @ApiOperation(value = "删除医生全局图文咨询费", httpMethod = "POST")
    public Result<Void> deleteGlobalConsultFee(@Valid @RequestBody UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        updateGlobalConsultFeeRequest.setOperatorId(ucUserId);
        updateGlobalConsultFeeRequest.setOperatorRole(role);
        consultFeeConfigFacade.deleteGlobalConsultFee(updateGlobalConsultFeeRequest);
        return Result.success();
    }

    @GetMapping("/query-by-id/find-all")
    @ApiOperation(value = "根据医生id和患者id查询医生图文咨询费(返回所有满足条件的规则)", httpMethod = "GET")
    public Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcIdFindAll(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder().ucPatientId(ucPatientId).ucDoctorId(ucDoctorId).configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue()).build();
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByUcIdFindAll(cureChargeFeeRequest));
    }

    @GetMapping("/query-by-id/find-one")
    @ApiOperation(value = "根据医生id和患者id查询医生图文咨询费(仅返回指定医患的配置,不返回其余全局配置)", httpMethod = "POST")
    public Result<CureConsultFeeResponse> queryConsultFeeConfigByUcIdFindOne(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder().ucPatientId(ucPatientId).ucDoctorId(ucDoctorId).configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue()).build();
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByUcIdFindOne(cureChargeFeeRequest));
    }
}
