package com.drstrong.health.cure.controller.cure.inner;

import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.cure.facade.ConsultFeeConfigFacade;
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
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/10/30 14:38
 */
@Validated
@RestController
@RequestMapping("/cure/inner/consult-fee")
@Api(tags = "医生诊费设置/查询 内部接口")
public class InnerConsultFeeConfigController {
    @Resource
    ConsultFeeConfigFacade consultFeeConfigFacade;

    @PostMapping("/query-by-ucDoctorId")
    @ApiOperation(value = "根据医生id查询医患图文咨询费", httpMethod = "POST")
    public Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcDoctorId(@RequestBody CureChargeFeeRequest cureChargeFeeRequest) {
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorId(cureChargeFeeRequest));
    }

    @PostMapping("/query-phone-by-ucDoctorId")
    @ApiOperation(value = "根据医生id查询医患电话咨询费", httpMethod = "POST")
    public Result<List<CureConsultFeeResponse>> queryPhoneConsultFeeConfigByUcDoctorId(@RequestBody CureChargeFeeRequest cureChargeFeeRequest) {
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorIdPublic(cureChargeFeeRequest));
    }

    @PostMapping("/query-by-ucDoctorId/find-one")
    @ApiOperation(value = "根据医生查询医患图文咨询费列表(每对医患按规则返回一条)", httpMethod = "POST")
    public Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcDoctorIdFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest) {
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest));
    }

    @PostMapping("/query-by-ucDoctorId/find-phone-one")
    @ApiOperation(value = "根据医生查询医患电话咨询费列表(每对医患按规则返回一条)", httpMethod = "POST")
    @Deprecated
    public Result<List<CureConsultFeeResponse>> queryPhoneConsultFeeConfigByUcDoctorIdFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest) {
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
        return Result.success(consultFeeConfigFacade.queryPhoneConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest));
    }

    @PostMapping("/query-by-consultType/find-one")
    @ApiOperation(value = "根据医生查询医患图文、电话、视频咨询费列表(每对医患按规则返回一条)", httpMethod = "POST")
    public Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByConsultTypeFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest) {
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByConsultTypeFindOne(cureChargeFeeRequest));
    }

    @PostMapping("/query-by-ucPatientId")
    @ApiOperation(value = "根据患者id查询医患图文咨询费", httpMethod = "POST")
    public Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcPatientId(@RequestBody CureChargeFeeRequest cureChargeFeeRequest) {
        if (cureChargeFeeRequest.getServiceType() == null) {
            cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        }
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByUcPatientId(cureChargeFeeRequest));
    }

    @PostMapping("/query-by-ucPatientId/find-one")
    @ApiOperation(value = "根据患者id查询医患图文咨询费", httpMethod = "POST")
    @Deprecated
    public Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcPatientIdFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest) {
        if (cureChargeFeeRequest.getServiceType() == null) {
            cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        }
        return Result.success(consultFeeConfigFacade.queryConsultFeeConfigByUcPatientIdFindOne(cureChargeFeeRequest));
    }

    @GetMapping("/global/query-by-ucDoctorId")
    @ApiOperation(value = "查询医生全局图文咨询费", httpMethod = "GET")
    public Result<List<GlobalConsultFeeResponse>> queryGlobalConsultFee(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("configStatus") Integer configStatus) {
        return Result.success(consultFeeConfigFacade.queryGlobalConsultFee(ucDoctorId, configStatus));
    }

    @GetMapping("/global/query-all-by-ucDoctorId")
    @ApiOperation(value = "查询医生全局全部的咨询费", httpMethod = "GET")
    public Result<List<GlobalConsultFeeResponse>> queryAllGlobalConsultFee(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("configStatus") Integer configStatus) {
        return Result.success(consultFeeConfigFacade.queryAllGlobalConsultFee(ucDoctorId, configStatus));
    }

    @GetMapping("/global/init")
    @ApiOperation(value = "初始化医生全局图文咨询费、电话咨询费、视频咨询费配置(新医生审核通过后执行该步骤)", httpMethod = "GET")
    public Result<Void> initGlobalConsultFee(@RequestParam("ucDoctorId") Long ucDoctorId) {
        // 图文问诊
        consultFeeConfigFacade.initGlobalConsultFee(ucDoctorId);
        // 电话问诊
        consultFeeConfigFacade.initPhoneGlobalConsultFee(ucDoctorId);
        // 视频问诊
        consultFeeConfigFacade.initVideoGlobalConsultFee(ucDoctorId);
        return Result.success();
    }
}
