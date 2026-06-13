package com.drstrong.health.assistant.feign;

import com.drstrong.health.assistant.bo.PatientDoctorCureBO;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.response.LatestDoctorVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.cure.CureReserveDoctorNumDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderCommonRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.request.cure.ReservedConfirmV2Request;
import com.drstrong.health.common.response.cure.*;
import com.drstrong.health.common.response.doctorassistant.CallInfoVO;
import com.drstrong.health.common.vo.cure.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author liping
 * @since 2022/5/31
 */
@FeignClient(name = ServiceNameConstants.CURE)
public interface ICureFeignClient {

    /**
     * 医助帮助患者发起问诊
     * @param groupId 群组id
     * @param consultType 问诊类型：0图文问诊、1音视频问诊
     * @param ucDoctorId 医生用户中心id
     * @param ucPatientId 患者用户中心id
     * @param ucDoctorAssistantId 医助患者用户中心id
     * @param patientDiseaseId 患者就诊记录id
     * @return
     */
    @PostMapping("/cure/inner/consult/doctorAssistant-start")
    Result<Long> doctorAssistantStartConsult(@RequestParam("groupId") String groupId,
                                             @RequestParam("consultType") Integer consultType,
                                             @RequestParam("ucDoctorId") Long ucDoctorId,
                                             @RequestParam("ucPatientId") Long ucPatientId,
                                             @RequestParam("ucDoctorAssistantId") Long ucDoctorAssistantId,
                                             @RequestParam("patientDiseaseId") String patientDiseaseId);

    /**
     * 根据问诊id和群组id获取获取医助id和患者就诊记录id
     * @param consultId
     * @param groupId
     * @return
     */
    @GetMapping("/cure/inner/consult/get-msgInfo-by-consultIdAndGroupId")
    Result<Map<String, Object>> getMsgInfoByConsultIdAndGroupId(@RequestParam("consultId") Long consultId,
                                                                @RequestParam("groupId") String groupId);

    /**
     * 信息发送成功后修改状态
     * @param consultId
     * @param groupId
     * @return
     */
    @PostMapping("/cure/inner/consult/change-send-status")
    Result<Void> changeSendStatus(@RequestParam("consultId") Long consultId,
                                  @RequestParam("groupId") String groupId);

    /**
     * 查询预约单状态
     * @param reserveId
     * @return
     */
    @GetMapping("/cure/inner/reserve/state")
    Result<Integer> getReserveState(@RequestParam("reserveId") Long reserveId);


    /**
     * 查询预约单状态
     * @param reserveId
     * @return
     */
    @GetMapping("/cure/inner/reserve/stateBySn")
    Result<Integer> getReserveState(@RequestParam("reserveSn") String reserveSn);

    /**
     * 筛选预约单状态为待确认的预约记录ids
     * @param reserveIdsMap
     * @return
     */
    @PostMapping("/cure/inner/reserve/filter/state")
    Result<List<Long>> getFilterReserveIds(@RequestBody Map<String, List<Long>> reserveIdsMap);


    /**
     * 统计日期和问诊状态查询问诊
     * @param startDate
     * @param consultStatus
     * @return
     */
    @GetMapping("/cure/inner/getCureByDateAndStatus")
    Result<List<PatientDoctorCureBO>> getCureByDateAndStatus(@RequestParam("startDate") LocalDate startDate, @RequestParam("consultStatus") Integer consultStatus);

    /**
     * 查询状态为待确认的预约挂号预约单
     * @return
     */
    @PostMapping("/cure/inner/reserve/getCureReserveList")
    Result<List<CureReserveWorkOrderDTO>> getCureReserveList();


    /**
     * 获取患者最近咨询绑定的医生
     *
     * @param ucPatientId uc患者id
     * @return {@link Result}<{@link LatestDoctorVO}>
     */
    @GetMapping("/cure/inner/doctor/latest")
    Result<LatestDoctorVO> getLatestDoctor(@RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/cure/consult/getStatusById")
    @ApiOperation(value = "通过问诊ID获取问诊状态", httpMethod = "GET")
    Result<Integer> getConsultInfoByDoctorAndPatient(@RequestParam("id") Long id);


    @GetMapping("/cure/inner/selectCureCountByDateAndIdAndCreatTime")
    @ApiOperation(value = "根据创建时间范围，查询患者新增问政数量", httpMethod = "GET")
    Result<Integer> selectCureCountByDateAndIdAndCreatTime(
            @RequestParam("ucPatientId") Long ucPatientId
            ,@RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    );


    @GetMapping("/cure/inner/selectCureReserveCountByDateAndIdAndCreatTime")
    @ApiOperation(value = "根据创建时间范围，查询患者新增预约挂号数量", httpMethod = "GET")
    Result<Integer> selectCureReserveCountByDateAndIdAndCreatTime(
            @RequestParam("ucPatientId")Long ucPatientId
            ,@RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    ) ;

    @PostMapping("/cure/inner/getYesterdayCureConsults")
    @ApiOperation(value = "查询患者昨天问诊信息", httpMethod = "POST")
    Result<List<CureConsultPatientDateVO>> getYesterdayCureConsults(@RequestBody Set<Long> ucPatientIds);

    @PostMapping("/cure/inner/getYesterdayCureReserves")
    @ApiOperation(value = "根据患者id集合获取昨日的预约单", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> getYesterdayCureReserves(@RequestBody Set<Long> ucPatientIds);

    @PostMapping("/cure/inner/getTomorrowWaitForCureReserves")
    @ApiOperation(value = "获取明日医生待就诊预约单数", httpMethod = "POST")
    Result<List<CureReserveDoctorNumDTO>> getTomorrowWaitForCureReserves(@RequestParam("localDate") LocalDate localDate);

    @PostMapping("/cure/inner/getYesterdayNotCompletedCureReserves")
    @ApiOperation(value = "获取昨天未完成的预约单", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> getYesterdayNotCompletedCureReserves(@RequestParam("localDate") LocalDate localDate);

    @PostMapping("/cure/inner/getUnconfirmedCureReservesByDate")
    @ApiOperation(value = "根据日期获取待确认的预约单", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> getUnconfirmedCureReservesByDate(@RequestParam("localDate") LocalDate localDate);

    @PostMapping("/cure/inner/getToConsultCureReservesByDate")
    @ApiOperation(value = "根据日期获取待就诊的预约单", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> getToConsultCureReservesByDate(@RequestParam("localDate") LocalDate localDate);

    @PostMapping("/cure/inner/getOfflineToConsultCureReservesByDate")
    @ApiOperation(value = "根据日期获取线下门诊待就诊的预约单", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> getOfflineToConsultCureReservesByDate(@RequestParam("localDate") LocalDate localDate);

    @PostMapping("/cure/inner/getContactedCureReservesByDate")
    @ApiOperation(value = "根据日期获取已完成的预约单", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> getContactedCureReservesByDate(@RequestParam("localDate") LocalDate localDate);

    @PostMapping("/cure/inner/getSourceReserveByUcDoctorIdAndPatientId")
    @ApiOperation(value = "根据医患id查询是否存在有来源且确定的复诊日期", httpMethod = "POST")
    Result<Boolean> getSourceReserveByUcDoctorIdAndPatientId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/cure/inner/baseDetail")
    @ApiOperation(value = "预约详情", httpMethod = "GET")
    Result<CureReserveInfoResponse> baseDetail(@RequestParam(value = "reserveId") Long reserveId);

    @PostMapping("/cure/inner/reserve/list")
    @ApiOperation(value = "新版预约列表内部接口", httpMethod = "POST")
    Result<PageResult<CureReserveInfoResponse>> reserveList(CureReserveOrderNewRequest request);

    @GetMapping("/cure/reservation/drReserveStatistics/last")
    @ApiOperation(value = "根据医生ID查询最近的一条消息：明日预约复诊", httpMethod = "GET")
    CommonResponse<ReserveStatisticsResponse> getLastDrReserveStatistics(@RequestParam(value = "ucDoctorId") Long ucDoctorId);

    @GetMapping("/cure/inner/existWriteOffRecord")
    @ApiOperation(value = "根据工单id查询是否存在核销记录", httpMethod = "GET")
    Result<Boolean> existWriteOffRecord(@RequestParam(value = "workOrderId") Long workOrderId);

    @PostMapping("/cure/inner/existReserveByUcUserIdAndTime")
    @ApiOperation(value = "根据工单id查询是否存在新增预约单记录", httpMethod = "POST")
    Result<Boolean> existReserveByUcUserIdAndTime(@RequestBody CureReserveOrderNewRequest cureReserveOrderNewRequest);

    @GetMapping("/cure/inner/baseDetailList")
    @ApiOperation(value = "预约详情集合", httpMethod = "GET")
    Result<List<CureReserveInfoResponse>> baseDetailList(@RequestBody CureReserveOrderNewRequest cureReserveOrderNewRequest);

    @GetMapping("/cure/inner/getConsultRecently")
    @ApiOperation(value = "根据医患id查询最近一次支付成功的问诊信息", httpMethod = "GET")
    Result<CureConsultRecentlyVO> getConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);


    @GetMapping("/cure/inner/getGraphicsOrPhoneConsultRecently")
    @ApiOperation(value = "根据医患id查询最近一次图文或电话支付成功的问诊信息", httpMethod = "GET")
    Result<CureConsultRecentlyVO> getGraphicsOrPhoneConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/cure/reserve/reversedConfirmBatch")
    @ApiOperation(value = "医生和患者确认复诊信息接口",httpMethod="POST")
    CommonResponse<Boolean> reversedConfirmBatch(@RequestBody List<ReservedConfirmV2Request> cureReserveConfirmListRequest);

    @GetMapping("/cure/inner/getCureReserveInfo")
    @ApiOperation(value = "根据条件获取预约单ID集合", httpMethod = "GET")
    Result<List<Long>> getCureReserveInfo(@RequestParam(value = "idList",required = false) List<Long> idList, @RequestParam(value = "reserveState",required = false) Integer reserveState,@RequestParam(value = "formDateTime",required = false) String formDateTime,@RequestParam(value = "toDateTime",required = false) String toDateTime);
    @PostMapping("/cure/inner/selectConsultChargeGlobalVOById")
    @ApiOperation(value = "通过ucDoctorId/doctorId查询医生的基本配置信息", httpMethod = "POST")
    Result<ConsultChargeGlobalVO> selectConsultChargeGlobalVOById(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                                  @RequestParam(value = "doctorId", required = false) Long doctorId);

    @GetMapping("/cure/inner/getDoctorFeeOrDefault")
    @ApiOperation(value = "获取医生诊费或默认诊费", httpMethod = "GET")
    Result<Integer> getDoctorFeeOrDefault(@RequestParam("ucDoctorId") Long ucDoctorId,
                                          @RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("/cure/inner/getDoctorFeeListByUcId/new")
    @ApiOperation(value = "批量获取医生对患者的诊费或默认诊费New", httpMethod = "GET")
    Result<Map<Long, List<CureConsultFeeResponse>>> getDoctorFeeListByUcIdNew(CureChargeFeeRequest request);

    @ApiOperation(value = "根据复诊预约单 id 批量查询", httpMethod = "POST")
    @PostMapping(value = "/cure/inner/listByReserveIdListOrSnList")
    Result<List<CureReserveDTO>> listByReserveIdListOrSnList(@RequestBody CureReserveOrderCommonRequest cureReserveOrderCommonRequest);

    @GetMapping("/cure/inner/baseDetailToMap")
    @ApiOperation(value = "预约单详情Map", httpMethod = "GET")
    Result<Map<Long, CureReserveInfoResponse>> baseDetailToMap(@RequestParam(value = "reserveIds") List<Long> reserveIds);

    @GetMapping("/cure/inner/getCureReserveListByCreateAndUcPatientId")
    @ApiOperation(value = "根据创建日期和医生列表获取预约单信息", httpMethod = "GET")
    Result<List<CureReserveInfoResponse>> getCureReserveListByCreateAndUcPatientId(@RequestParam("localDate") LocalDateTime createTime, @RequestParam(value = "ucPatientIds", required = false) List<Long> ucPatientIds);

    @GetMapping("/cure/inner/getOnlyConsultRecently")
    @ApiOperation(value = "查询最近一次的问诊信息", httpMethod = "GET")
    Result<CureConsultPatientDateVO> getOnlyConsultRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/cure/inner/selectCureRecently")
    @ApiOperation(value = "查询最近一次的预约单信息", httpMethod = "GET")
    Result<CureReserveInfoResponse> selectCureRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/cure/inner/reserve/queryList")
    @ApiOperation(value = "预约单列表通用查询接口", httpMethod = "POST")
    Result<List<CureReserveWorkOrderDTO>> queryList(@RequestBody CureReserveOrderNewRequest request);

    @GetMapping("/cure/inner/updateSendSmsStatus")
    @ApiOperation(value = "修改预约单待确认短信发送状态", httpMethod = "GET")
    Result<Void> updateSendSmsStatus(@RequestParam("reserveId") Long reserveId, @RequestParam("sendSmsStatus") Integer sendSmsStatus);

    @GetMapping("/cure/consult/inner/getLastConsultByGroupId")
    @ApiOperation(value = "根据群聊ID查询最近一次问诊", httpMethod = "GET")
    Result<Boolean> checkLastConsultByGroupId(@RequestParam("groupId") String groupId);

    @PostMapping("/cure/inner/consult/doctorTeam-start")
    @ApiOperation(value = "医生团队接诊发起免费问诊", httpMethod = "POST")
    Result<CureConsultVO> doctorTeamStartConsult(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    @GetMapping("/cure/inner/getToConsultCureReservesByDoctorPatientAndDate")
    @ApiOperation(value = "根据医患ID和日期查询待就诊的预约单列表", httpMethod = "GET")
    Result<List<CureReserveWorkOrderDTO>> getToConsultCureReservesByDoctorPatientAndDate(@RequestParam(value = "ucDoctorId") Long ucDoctorId, @RequestParam(value = "ucPatientId") Long ucPatientId, @RequestParam("localDate") LocalDate localDate);

    @GetMapping("/cure/inner/consult-fee/global/query-by-ucDoctorId")
    @ApiOperation(value = "查询医生全局图文咨询费", httpMethod = "GET")
    Result<List<GlobalConsultFeeResponse>> queryGlobalConsultFee(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("configStatus") Integer configStatus);

    @GetMapping("/cure/inner/consult-fee/global/query-all-by-ucDoctorId")
    @ApiOperation(value = "查询医生全局全部的咨询费", httpMethod = "GET")
    Result<List<GlobalConsultFeeResponse>> queryAllGlobalConsultFee(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("configStatus") Integer configStatus);

    @PostMapping("/cure/inner/queryCureConsultInfoList")
    @ApiOperation("查询问诊列表数据")
    Result<List<CureConsultVO>> queryCureConsultInfoList(@RequestBody List<Long> cureConsultIdList);

    @GetMapping("/cure/inner/consult/getConsultReservationInfoByConsultId")
    @ApiOperation(value = "查询电话咨询详情", httpMethod = "GET")
    Result<ConsultReservationInfoResponse> getConsultReservationInfoByConsultId(@RequestParam("consultId") Long consultId);

    @PostMapping("/inner/cure/consult-reservation/getCallInfoVOMap")
    @ApiOperation("查询电话咨询通话记录")
    Result<Map<Long, CallInfoVO>> getCallInfoVOMap(@RequestBody List<Long> consultIdList);

    @PostMapping("/inner/cure/consult-reservation/getByConsultIds")
    @ApiOperation("查询咨询记录数据")
    Result<List<ConsultReservationInfoVO>> getByConsultIds(@RequestBody List<Long> consultIdList);
}
