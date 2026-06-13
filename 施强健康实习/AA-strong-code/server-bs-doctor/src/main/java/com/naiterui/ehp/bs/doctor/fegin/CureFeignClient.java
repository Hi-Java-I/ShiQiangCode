package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.HospitalClinicScheduleRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResponse;
import com.drstrong.health.common.response.cure.ReserveStatisticsResponse;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.naiterui.ehp.bs.doctor.bo.EvaluationScoreQueryBO;
import com.naiterui.ehp.bs.doctor.dto.RemindDTO;
import com.naiterui.ehp.bs.doctor.vo.DoctorPatientConsultInfoVO;
import com.naiterui.ehp.bs.doctor.vo.EvaluationScoreVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


@FeignClient(name = ServiceNameConstants.CURE, path = "/cure")
public interface CureFeignClient {


    /**
     * 医生获取患者的问诊次数和上次咨询时间
     *
     * @param doctorId  旧id
     * @param patientId 旧id
     * @return
     */
    @GetMapping("/consult/count")
    CommonResponse<DoctorPatientConsultInfoVO> countConsultByDoctorIdAndPatientId(@RequestParam("doctorId") Long doctorId,
                                                                                  @RequestParam("patientId") Long patientId);


    /**
     * 医生获取患者的问诊次数和上次咨询时间【批量】
     *
     * @param params
     * @return
     */
    @PostMapping("/consult/count/batch")
    CommonResponse<List<DoctorPatientConsultInfoVO>> batchCountConsultByDoctorIdAndPatientId(@RequestBody List<DoctorPatientConsultInfoVO> params);

    /**
     * 获取 满意度评价及得分
     *
     * @param type
     * @param ucDoctorId
     * @return
     */
    @PostMapping("/inner/evaluation/score")
    CommonResponse<EvaluationScoreVO> score(@RequestParam("type") Integer type, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/dr-consult-charge-global/saveIfNotExist")
    @ApiOperation(value = "保存如果不存在则新增", httpMethod = "POST")
    Result<Integer> saveIfNotExist(@RequestBody ConsultChargeGlobalVO chargeGlobalVO);

    @PostMapping("/inner/evaluation/doctor/avgEvaluationScore")
    @ApiOperation(value = "医生平均评价分", httpMethod = "POST")
    CommonResponse<Map<Long, BigDecimal>> getDoctorAvgEvaluationScore(@RequestBody EvaluationScoreQueryBO queryBO);

    /**
     * 记录医生收益提醒
     *
     * @param remindDTOS
     * @return
     */
    @PostMapping("/inner/remind/addIncomeRemind")
    @ApiOperation(value = "医生收益提醒", httpMethod = "POST")
    CommonResponse<Boolean> addIncomeRemind(@RequestBody List<RemindDTO> remindDTOS);

    /**
     * 获取医生收益提醒
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/inner/remind/getIncomeRemind")
    @ApiOperation(value = "获取医生收益更新提醒", httpMethod = "GET")
    CommonResponse<Integer> getIncomeRemind(@RequestParam("ucDoctorId") Long ucDoctorId);


    @GetMapping("/reservation/drReserveStatistics/last")
    @ApiOperation(value = "根据医生ID查询最近的一条消息：明日预约复诊", httpMethod = "POST")
    CommonResponse<ReserveStatisticsResponse> getLastDrReserveStatistics(@RequestParam(value = "ucDoctorId") Long ucDoctorId);

    @PostMapping("/inner/hospital/appointment/getClinicSchedule")
    @ApiOperation(value = "查询医院排班信息", httpMethod = "POST")
    cn.strong.common.base.Result<List<HospitalClinicScheduleResponse>> getClinicSchedule(@RequestBody HospitalClinicScheduleRequest req);

    @PostMapping("/inner/hospital/branch/list")
    cn.strong.common.base.Result<List<HospitalBranchInfoResponse>> listHospitalBranchInfo(@RequestBody HospitalBranchInfoDTO dto);

    @GetMapping("/inner/getOnlyConsultRecently")
    @ApiOperation(value = "查询最近一次的问诊信息", httpMethod = "GET")
    Result<CureConsultPatientDateVO> getOnlyConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/inner/consult/get-by-ids")
    Result<List<CureConsultResponse>> getCureConsultByIds(@RequestBody List<Long> consultIds);

    @GetMapping("/inner/consult-fee/global/init")
    @ApiOperation(value = "初始化医生全局图文咨询费和电话咨询费(新医生审核通过后执行该步骤)", httpMethod = "GET")
    Result<Void> initGlobalConsultFee(@RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/inner/consult-fee/query-by-ucDoctorId")
    @ApiOperation(value = "根据医生id查询医患图文咨询费", httpMethod = "POST")
    Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcDoctorId(@RequestBody CureChargeFeeRequest cureChargeFeeRequest);

    @PostMapping("/inner/consult-fee//query-by-ucDoctorId/find-one")
    @ApiOperation(value = "根据医生查询医患图文咨询费列表(每对医患按规则返回一条)", httpMethod = "POST")
    Result<List<CureConsultFeeResponse>> queryConsultFeeConfigByUcDoctorIdFindOne(@RequestBody CureChargeFeeRequest cureChargeFeeRequest);
}
