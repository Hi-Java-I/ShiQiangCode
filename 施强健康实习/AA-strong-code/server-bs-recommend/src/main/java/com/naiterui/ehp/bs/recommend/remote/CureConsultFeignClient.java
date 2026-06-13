package com.naiterui.ehp.bs.recommend.remote;

import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.cure.CureHealthPreQueryDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.cure.CureReserveHealthPreDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.CureReserveInfoRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.cure.CureReserveDateVO;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.naiterui.ehp.bs.recommend.dto.CureConsultDTO;
import com.naiterui.ehp.bs.recommend.vo.CureConsultDetailVO;
import com.naiterui.ehp.bs.recommend.vo.SimpleCureConsultVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceNameConstants.CURE)
public interface CureConsultFeignClient {

    @GetMapping("/cure/consult/detail")
    CommonResponse<CureConsultDetailVO> detail(@RequestParam("consultId") Long consultId);

    /**
     * 医生续方时，获取问诊id
     *
     * 续方底层逻辑改造（包括医生在IM中点击续方），续方发出后，需要把该处方和问诊关联
     * 1不在问诊中，自动生成一条免费的问诊；
     * 2在问诊中，正常发送，将该处方所产生的积分关联到该问诊中；
     * 3待接诊状态，自动接诊；
     * 4待支付状态关闭待支付订单，生成新问诊
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param source 续方来源：6医生主动续方，7患者申请续方，8预病历。问诊中需要保存此字段
     * @return 问诊id
     */
//    @PostMapping("/cure/inner/get-consult-id-for-xufang")
//    Long getConsultIdForXuFang(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("source") Integer source);

    @PostMapping("/cure/inner/get-consult-id-for-xufang/v2")
    Long getConsultIdForXuFangV2(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("source") Integer source, @RequestParam("patientProfileId") Long patientProfileId );

    @PostMapping("/treatment-service-fee-setting-log/inner/insert")
    @ApiOperation(value = "插入诊疗服务费设置记录", httpMethod = "POST")
    Result<Void> insert(@RequestBody @Valid TreatmentServiceFeeSettingLogAddRequest request);


    @PostMapping("/treatment-service-fee-setting-log/inner/selectByCureId")
    @ApiOperation(value = "通过问诊ID查询", httpMethod = "POST")
    Result<TreatmentServiceFeeSettingLogResponse> selectByCureId(@RequestBody @Valid TreatmentServiceFeeSettingLogRequest request);

    @GetMapping("/cure/consult/inner/selectCureByUcPatientIdUcDoctorId")
    @ApiOperation(value = "selectCureByUcPatientIdUcDoctorId", httpMethod = "GET")
    Result<CureConsultVO> selectCureByUcPatientIdUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("consultStatus")Integer consultStatus);


    @GetMapping("/cure/consult/inner/selectCureByUcPatientIdUcDoctorIdV2")
    @ApiOperation(value = "selectCureByUcPatientIdUcDoctorIdV2", httpMethod = "GET")
    Result<CureConsultVO> selectCureByUcPatientIdUcDoctorIdV2(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("consultStatus")Integer consultStatus);


    @PostMapping("/treatment-service-fee-setting-log/inner/queryTreatmentServiceFeeSettingLogs")
    @ApiOperation(value = "通过参数查询", httpMethod = "POST")
    Result<List<TreatmentServiceFeeSettingLogResponse>> queryTreatmentServiceFeeSettingLogs(@RequestBody @Valid TreatmentServiceFeeSettingLogRequest request);

    /**
     * 确认保存复诊预约记录
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("/cure/inner/confirmSaveReserve")
    @ApiOperation(value = "确认保存复诊预约记录", httpMethod = "POST")
    Result<CureReserveInfoResponse> confirmSaveReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest);

    /**
     * 保存复诊预约记录(支持预保存)
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("/cure/inner/saveReserve")
    @ApiOperation(value = "保存复诊预约记录(支持预保存)", httpMethod = "POST")
    Result<CureReserveInfoResponse> saveReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest);

    /**
     * 根据医患ID及处方ID查询已有的复诊预约信息
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("cure/inner/getEffectiveReserveInfo")
    @ApiOperation(value = "根据医患ID及处方ID查询已有的复诊预约信息", httpMethod = "POST")
    Result<CureReserveInfoResponse> getEffectiveReserveInfo(@RequestBody CureReserveInfoRequest cureReserveInfoRequest);

    /**
     * 作废处方时失效复诊预约
     *
     * @param cureReserveInfoRequest
     * @return
     */
    @PostMapping("cure/inner/invalidReserve")
    @ApiOperation(value = "作废处方时失效复诊预约", httpMethod = "POST")
    Result<Void> invalidReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest);

    @GetMapping("/cure/inner/getCureReserveByBusinessTypeAndId")
    Result<CureReserveDTO> getCureReserveByBusinessTypeAndId(@RequestParam("businessType") Integer businessType, @RequestParam("businessId") String businessId);

    @GetMapping(value = "/cure/inner/getCureReserveByBusinessTypeAndIds")
    Result<List<CureReserveDTO>> getCureReserveByBusinessTypeAndIds(@RequestParam("businessType") Integer businessType, @RequestParam("businessIds") List<String> businessIds);

    @PostMapping(value = "/cure/inner/selectCureReserveList")
    Result<List<CureReserveHealthPreDTO>> selectCureReserveList(@RequestBody CureHealthPreQueryDTO cureHealthPreQueryDTO);

    @PostMapping(value = "/cure/inner/start/consult")
    Result<SimpleCureConsultVO> startConsult(@RequestBody CureConsultDTO cureConsultDTO);

    @GetMapping("/cure/reserve/queryLimitAndDefaultDate")
    @ApiOperation(value = "查询预约单限制和系统推荐日期", httpMethod = "GET")
    Result<CureReserveDateVO> queryLimitAndDefaultDate(@RequestParam(value = "reserveDate", required = false) String reserveDate);

    @GetMapping("/cure/inner/getOnlyConsultRecently")
    @ApiOperation(value = "查询最近一次的问诊信息", httpMethod = "GET")
    Result<CureConsultPatientDateVO> getOnlyConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/cure/inner/doctor-fee-config/get")
    @ApiOperation(value = "获取医生诊疗费配置", httpMethod = "POST")
    Result<DoctorConsultationFeeConfigVo> getFeeConfig(@RequestParam Long ucDoctorId, @RequestParam(required = false, defaultValue = "0") Long ucPatientId);

    @PostMapping("/cure/inner/getDoctorFeeOrDefaultListByUcId")
    @ApiOperation(value = "获取医生问诊费", httpMethod = "POST")
    Result<Map<Long, Integer>> getDoctorFeeOrDefaultListByUcId(@RequestBody CureChargeFeeRequest request);

    @GetMapping("/cure/inner/selectCureRecently")
    @ApiOperation(value = "查询最近一次的预约单信息", httpMethod = "GET")
    Result<CureReserveInfoResponse> selectCureRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/cure/inner/getToConsultCureReservesByDoctorPatientAndDate")
    @ApiOperation(value = "根据医患ID和日期查询待就诊的预约单列表", httpMethod = "GET")
    Result<List<CureReserveWorkOrderDTO>> getToConsultCureReservesByDoctorPatientAndDate(@RequestParam(value = "ucDoctorId") Long ucDoctorId, @RequestParam(value = "ucPatientId") Long ucPatientId, @RequestParam("localDate") LocalDate localDate);

}
