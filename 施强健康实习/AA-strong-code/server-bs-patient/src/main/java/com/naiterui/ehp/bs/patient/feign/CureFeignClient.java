package com.naiterui.ehp.bs.patient.feign;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.vo.PatientDoctorConsultInfoVO;
import com.drstrong.health.common.vo.cure.AppointmentCardVO;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.common.vo.cure.CureReserveAssistantRequest;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.naiterui.ehp.bs.patient.dto.cure.SimpleConsultChargeDTO;
import com.naiterui.ehp.bs.patient.vo.doctor.CureServicePackVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:52 2021/9/8
 */
@FeignClient(name = "health-cure")
public interface CureFeignClient {
    @GetMapping(value = "/cure/api/my-doctor/service-packet-batch")
    CommonResponse<Map<Integer, List<CureServicePackVO>>> checkServiceOnBatch(@RequestParam("hospitalIdList") List<Integer> hospitalIdList, @RequestParam("patientUserId") Long patientUserId);


    /**
     * 患者获取和医生的问诊状态和诊费
     * @param patientId
     * @param doctorIds
     * @return
     * @throws Exception
     */
    @GetMapping("/cure/consult/status")
    @ApiOperation(value = "患者获取和医生的问诊状态", httpMethod = "POST")
    CommonResponse<List<PatientDoctorConsultInfoVO>> getConsultInfoByDoctorAndPatient(@RequestParam("patientId") Long patientId, @RequestParam("doctorIds") List<Long> doctorIds);

    /**
     * 根据随访量表发送id获取复诊提醒内容
     *
     * @param surveySendId
     * @return {@link  String}
     */
    @GetMapping("/cure/re-consult-remind/inner/get-remind-content")
    @ApiOperation(value = "根据随访量表发送id获取复诊提醒内容", httpMethod = "GET")
    String getRemindContentBySurveySendId(@RequestParam(value = "surveySendId") Long surveySendId);


    /**
     * 获取医生诊费
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    @GetMapping("/cure/inner/getDoctorFee")
    @ApiOperation(value = "获取医生诊费", httpMethod = "GET")
    SimpleConsultChargeDTO getDoctorFee(@RequestParam("ucDoctorId")Long ucDoctorId, @RequestParam("ucPatientId")Long ucPatientId);

    /**
     * 根据id查询复诊预约单是否推送医嘱消息
     * @param cureReserveId
     * @return
     */
    @GetMapping("/cure/inner/getCureReverseRemindFlagById")
    @ApiOperation(value = "根据id查询复诊预约单是否推送医嘱消息", httpMethod = "GET")
    Integer getCureReverseRemindFlagById(@RequestParam("cureReserveId") Long cureReserveId);

    /**
     * 根据id修改复诊预约单医嘱消息推送状态
     * @param cureReserveId
     * @return
     */
    @PostMapping("/cure/inner/updateCureReverseRemindFlagById")
    @ApiOperation(value = "根据id修改复诊预约单医嘱消息推送状态", httpMethod = "POST")
    void updateCureReverseRemindFlagById(@RequestParam("cureReserveId") Long cureReserveId);

    @PostMapping("/cure/inner/getUnFinishIdByUcPatientIdAndUcDoctorId")
    @ApiOperation(value = "根据患者医生和时间是否存在预约单", httpMethod = "POST")
    Result<Long> getUnFinishIdByUcPatientIdAndUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/cure/inner/getListByUcPatientIdAndUcDoctorId")
    @ApiOperation(value = "根据患者医生时间查询待就诊预约单列表", httpMethod = "POST")
    Result<Long> getListByUcPatientIdAndUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime);


    @PostMapping("/cure/reservation/setScanCache")
    @ApiOperation(value = "设置患者扫码预约单缓存", httpMethod = "POST")
    Result<Void> setScanCache(@RequestParam(value = "reserveId") Long reserveId);


    @GetMapping("/cure/reserve/getCureReserveId")
    @ApiOperation(value = "查询复诊预约单", httpMethod = "GET")
    CommonResponse<Long> getCureReserveId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/cure/inner/reserve/queryList")
    @ApiOperation(value = "预约单列表通用查询接口", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> queryList(@RequestBody CureReserveOrderNewRequest request);

    @GetMapping("/cure/inner/baseDetailToMap")
    @ApiOperation(value = "预约单详情Map", httpMethod = "GET")
    Result<Map<Long, CureReserveInfoResponse>> baseDetailToMap(@RequestParam(value = "reserveIds") List<Long> reserveIds);

    @PostMapping("/cure/reserve/patientLastAppointmentCard")
    @ApiOperation(value = "患者最新复诊预约", httpMethod = "POST")
    CommonResponse<AppointmentCardVO> getPatientLastAppointmentCard(@RequestBody CureReserveAssistantRequest cureReserveAssistantRequest);

    @GetMapping("/cure/inner/getDoctorPhoneConfiguration")
    @ApiOperation(value = "根据医生ucId和患者ucId查询医生电话咨询配置", httpMethod = "GET")
    Result<List<DoctorConsultationFeeConfigVo>> getDoctorPhoneConfiguration(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorIds") Set<Long> ucDoctorIds , @RequestParam("configStatus") Integer configStatus);

    @GetMapping("/cure/inner/getDoctorVideoConfiguration")
    @ApiOperation(value = "根据医生ucId和患者ucId查询医生视频咨询配置", httpMethod = "GET")
    Result<List<DoctorConsultationFeeConfigVo>> getDoctorVideoConfiguration(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorIds") Set<Long> ucDoctorIds , @RequestParam("configStatus") Integer configStatus);


    /**
     * 获取图文咨询查询医生诊费
     * @param cureChargeFeeRequest
     * @return
     */
    @PostMapping("/cure/inner/consult-fee/query-by-ucPatientId/find-one")
    @ApiOperation(value = "根据患者id查询医患图文咨询费", httpMethod = "POST")
    Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcPatientIdFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest);

    /**
     * 获取电话咨询查询医生诊费
     * @param cureChargeFeeRequest
     * @return
     */
    @PostMapping("/cure/inner/consult-fee/query-by-ucDoctorId/find-phone-one")
    @ApiOperation(value = "根据医生查询医患电话咨询费列表(每对医患按规则返回一条)", httpMethod = "POST")
    Result<List<CureConsultFeeResponse>> queryPhoneConsultFeeConfigByUcDoctorIdFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest);

    @PostMapping("/cure/inner/selectConsultChargeGlobalVOById")
    @ApiOperation(value = "通过ucDoctorId/doctorId查询医生的基本配置信息", httpMethod = "POST")
    Result<ConsultChargeGlobalVO> selectConsultChargeGlobalVOById(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId);

    @PostMapping("/cure/inner/consult-fee/query-by-consultType/find-one")
    @ApiOperation(value = "通过ucDoctorId/doctorId查询医生的基本配置信息", httpMethod = "POST")
    Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByConsultTypeFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest);

    @PostMapping("/cure/inner/selectConsultChargeBySource")
    @ApiOperation(value = "查询是否首诊免费", httpMethod = "POST")
    Result<Boolean> selectConsultChargeBySource(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId, @RequestParam(value = "doctorId", required = false) Long doctorId, @RequestParam(value = "source", required = false) Integer source);


}
