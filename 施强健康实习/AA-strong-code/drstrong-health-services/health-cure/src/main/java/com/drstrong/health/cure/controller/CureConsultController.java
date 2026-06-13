package com.drstrong.health.cure.controller;


import com.drstrong.health.common.dto.cure.PhoneConsultCallBackDTO;
import com.drstrong.health.common.dto.cure.PhoneConsultTimerDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.DoctorCureRecordReq;
import com.drstrong.health.common.response.cure.ConsultDurationInfoResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.*;
import com.drstrong.health.common.vo.cure.InitConsultReservationInfoVO;
import com.drstrong.health.cure.dto.CureConsultDTO;
import com.drstrong.health.cure.dto.MedicalGuideDTO;
import com.drstrong.health.cure.dto.PatientStartConsultDTO;
import com.drstrong.health.cure.dto.request.ConsultDoctorStatisticsRequest;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.request.ConsultationPushScaleRequest;
import com.drstrong.health.cure.request.GiftConsultTimesReq;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.vo.LatestDoctorVO;
import com.drstrong.health.cure.vo.consult.*;
import com.drstrong.health.cure.vo.consult.CureConsultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 问诊 前端控制器
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
@RestController
@RequestMapping("/cure/consult")
@Api(tags = "问诊")
public class CureConsultController {

    @Autowired
    ICureConsultService iCureConsultService;

    /**
     * 患者获取我的问诊记录
     *
     * @param current 当前页
     * @param size    每页显示条数
     * @return
     */
    @GetMapping("/my")
    @ApiOperation(value = "我的问诊记录", httpMethod = "GET")
    public CommonResponse<PageResult<CureConsultListVO>> listMyConsults(@RequestParam(value = "doctorUcId", required = false) Long doctorUcId,
                                                                        @RequestParam(value = "consultType", required = false) Integer consultType,
                                                                        @RequestParam(value = "consultStatus", required = false) Integer consultStatus,
                                                                        @RequestParam(value = "patientProfileSearchKey", required = false) String patientProfileSearchKey,
                                                                        @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                        @RequestParam(value = "size", defaultValue = "10", required = false) Integer size) {
        return iCureConsultService.listMyConsults(doctorUcId, consultType, consultStatus, patientProfileSearchKey, current, size);
    }


    @GetMapping("/inner/selectCureByUcPatientIdUcDoctorId")
    @ApiOperation(value = "selectCureByUcPatientIdUcDoctorId", httpMethod = "GET")
    public Result<CureConsultVO> selectCureByUcPatientIdUcDoctorId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("consultStatus") Integer consultStatus) {
        return Result.success(iCureConsultService.selectCureByUcPatientIdUcDoctorId(ucPatientId, ucDoctorId, consultStatus));
    }

    @GetMapping("/inner/selectCureByUcPatientIdUcDoctorIdV2")
    @ApiOperation(value = "selectCureByUcPatientIdUcDoctorIdV2", httpMethod = "GET")
    public Result<CureConsultVO> selectCureByUcPatientIdUcDoctorIdV2(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("consultStatus") Integer consultStatus) {
        return Result.success(iCureConsultService.selectCureByUcPatientIdUcDoctorIdV2(ucPatientId, ucDoctorId, consultStatus));
    }

    @GetMapping("/inner/getLastConsultByGroupId")
    @ApiOperation(value = "根据群聊ID判断最近一次问诊是否问诊中", httpMethod = "GET")
    public Result<Boolean> checkLastConsultByGroupId(@RequestParam("groupId") String groupId) {
        return Result.success(iCureConsultService.checkLastConsultByGroupId(groupId));
    }

    /**
     * 支付前的问诊查询
     *
     * @param consultId 问诊id
     * @return
     */
    @GetMapping("/info-before-pay")
    @ApiOperation(value = "支付前的问诊查询", httpMethod = "GET")
    public CommonResponse<CureConsultVO> getConsultInfoBeforePay(@RequestParam("consultId") Long consultId) {
        return iCureConsultService.getConsultInfoBeforePay(consultId);
    }

    /**
     * 问诊详情
     *
     * @param consultId 问诊id
     * @return
     */
    @GetMapping("/detail")
    @ApiOperation(value = "问诊详情", httpMethod = "GET")
    public CommonResponse<CureConsultDetailVO> detail(@RequestParam("consultId") Long consultId) {
        return iCureConsultService.detail(consultId);
    }

    /**
     * 删除
     *
     * @param consultId
     * @return
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除", httpMethod = "POST")
    public CommonResponse delete(@RequestParam("consultId") String consultId) {
        iCureConsultService.removeById(consultId);
        return CommonResponse.success();
    }

    /**
     * 医生发起问诊
     *
     * @param cureConsultDTO
     * @return
     */
    @PostMapping("/start")
    @ApiOperation(value = "医生发起问诊", httpMethod = "POST")
    public CommonResponse<SimpleCureConsultVO> startConsult(@RequestBody CureConsultDTO cureConsultDTO) {
        return iCureConsultService.startConsult(cureConsultDTO);
    }

    @GetMapping("/cancelPaymentAndSendCard")
    @ApiOperation(value = "患者取消支付推送卡片", httpMethod = "POST")
    public CommonResponse cancelPaymentAndSendCard(@RequestParam("consultId") Long consultId) {
        return iCureConsultService.cancelPaymentAndSendCard(consultId);
    }


    /**
     * 医生主动关闭问诊
     *
     * @param consultId
     * @return
     */
    @PostMapping("/doctor/close")
    @ApiOperation(value = "医生主动关闭问诊", httpMethod = "POST")
    public CommonResponse doctorCloseConsult(@RequestParam("consultId") Long consultId) {
        return iCureConsultService.doctorCloseConsult(consultId);
    }

    /**
     * 医生取消问诊
     *
     * @param consultId
     * @return
     */
    @PostMapping("/doctor/cancel")
    @ApiOperation(value = "医生取消问诊", httpMethod = "POST")
    public CommonResponse doctorCancelConsult(@RequestParam("consultId") Long consultId) {
        return iCureConsultService.doctorCancelConsult(consultId);
    }

    /**
     * 患者取消问诊
     *
     * @param consultId
     * @return
     */
    @GetMapping("/patient/cancel")
    @ApiOperation(value = "患者取消问诊", httpMethod = "POST")
    public CommonResponse patientCancelConsult(@RequestParam("consultId") Long consultId, @RequestParam(value = "orderSn", required = false) String orderSn) {
        return iCureConsultService.patientCancelConsult(consultId, orderSn);
    }

    /**
     * 获取是否开启医助和问诊剩余时间
     *
     * @param doctorId
     * @param patientId
     * @return
     */
    @GetMapping(value = "/info")
    @ApiOperation(value = "获取是否开启医助和问诊剩余时间", httpMethod = "GET")
    public CommonResponse<ConsultInfoVO> getConsultInfo(@RequestParam("doctorId") String doctorId, @RequestParam("patientId") String patientId) {
        /**
         * 将环信id转成用户中心id
         */
        Long ucPatientId = UserUtil.getUcUserIdByEmUserId(patientId);
        Long ucDoctorId = UserUtil.getUcUserIdByEmUserId(doctorId);
        return iCureConsultService.getConsultInfo(ucDoctorId, ucPatientId);
    }


    /**
     * 医生接诊
     *
     * @param consultId
     * @return {@link CommonResponse}
     * @author lx
     * @date 2021/12/22 15:12
     */
    @PostMapping("/doctor/accept")
    @ApiOperation(value = "医生接诊", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "consultId", value = "问诊id", required = true, paramType = "query", dataType = "Long")
    })
    public CommonResponse<Void> doctorAcceptConsult(@RequestParam("consultId") Long consultId) {
        return iCureConsultService.doctorAcceptConsult(consultId);
    }

    /**
     * 医生拒诊
     *
     * @param consultId
     * @param rejectType   为了兼容旧版本客户端，设置不必填
     * @param rejectReason 为了兼容旧版本客户端，设置不必填
     * @param remindTime   为了兼容旧版本客户端，设置不必填
     * @return {@link CommonResponse}
     * @author lx
     * @date 2021/12/22 15:12
     */
    @PostMapping("/doctor/reject")
    @ApiOperation(value = "医生拒诊", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "consultId", value = "问诊id", required = true, paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "rejectType", value = "拒诊类型，1太忙，2其他", required = false, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "rejectReason", value = "拒诊理由", required = false, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "remindTime", value = "提醒时间", required = false, paramType = "query", dataType = "Date")
    })
    public CommonResponse<Void> doctorRejectConsult(@RequestParam("consultId") Long consultId,
                                                    @RequestParam(value = "rejectType", required = false) Integer rejectType,
                                                    @RequestParam(value = "rejectReason", required = false) String rejectReason,
                                                    @RequestParam(value = "remindTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date remindTime) {
        return iCureConsultService.doctorRejectConsult(consultId, rejectType, rejectReason, remindTime);
    }

    /**
     * 医生获取我的问诊记录
     *
     * @param current       当前页
     * @param size          每页显示条数
     * @param consultStatus 问诊状态：无表示所有，1问诊中，2已结束，5待接诊
     * @return {@link CommonResponse< PageResult< CureConsultListVO>>}
     * @author lx
     * @date 2021/12/22 15:08
     */
    @GetMapping("/doctor/my")
    @ApiOperation(value = "医生端：我的问诊记录", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页", required = true, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "size", value = "每页显示条数", required = true, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "consultStatus", value = "问诊状态：无表示所有，1问诊中，2已结束，5待接诊", paramType = "query", dataType = "Integer")
    })
    public CommonResponse<PageResult<CureConsultListVO>> listDoctorMyConsults(@RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                              @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                                                              @RequestParam(value = "consultStatus", required = false) Integer consultStatus) {
        return iCureConsultService.listDoctorMyConsults(current, size, consultStatus);
    }

    /**
     * 获取问诊状态和剩余时间，
     * 如果是问诊中的，则为剩余问诊时间。如果是待接诊的，则为剩余待接诊时间。
     *
     * @param ucDoctorId  医生用户中心id
     * @param ucPatientId 患者用户中心id
     * @return {@link CommonResponse< ConsultInfoAndTimeLeftVO>}
     * @author lx
     * @date 2021/12/22 15:24
     */
    @GetMapping(value = "/status-info")
    @ApiOperation(value = "获取问诊状态和剩余时间", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucDoctorId", value = "医生用户中心id", required = true, paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "ucPatientId", value = "患者用户中心id", required = true, paramType = "query", dataType = "Long"),
    })
    public CommonResponse<ConsultInfoAndTimeLeftVO> getConsultStatusInfoByUcDoctorIdAndUcPatientId(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                                   @RequestParam("ucPatientId") Long ucPatientId,
                                                                                                   @RequestParam(value = "consultType", required = false) Integer consultType) {
        return iCureConsultService.getConsultStatusInfoByUcDoctorIdAndUcPatientIdAndStatus(ucDoctorId, ucPatientId, consultType);
    }

    /**
     * 获取问诊状态和剩余时间【根据环信id】
     * 如果是问诊中的，则为剩余问诊时间。如果是待接诊的，则为剩余待接诊时间。
     *
     * @param emDoctorId  医生环信id和用户中心id一样
     * @param emPatientId 患者环信id，以p开头
     * @return {@link CommonResponse< ConsultInfoAndTimeLeftVO>}
     * @author lx
     * @date 2021/12/29 17:17
     */
    @GetMapping(value = "/status-info/by-em-id")
    @ApiOperation(value = "【根据环信id】获取问诊状态和剩余时间", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "emDoctorId", value = "医生环信id,和用户中心id一样", required = true, paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "emPatientId", value = "患者环信id", required = true, paramType = "query", dataType = "string"),
    })
    public CommonResponse<ConsultInfoAndTimeLeftVO> getConsultStatusInfoByUcDoctorIdAndUcPatientId(@RequestParam("emDoctorId") String emDoctorId,
                                                                                                   @RequestParam("emPatientId") String emPatientId) {
        /**
         * 将环信id转成用户中心id
         */
        Long ucDoctorId = UserUtil.getUcUserIdByEmUserId(emDoctorId);
        Long ucPatientId = UserUtil.getUcUserIdByEmUserId(emPatientId);
        return iCureConsultService.getConsultStatusInfoByUcDoctorIdAndUcPatientIdAndStatus(ucDoctorId, ucPatientId, null);
    }

    /**
     * 获取医生未处理【待接诊和问诊中】的问诊个数
     *
     * @return {@link CommonResponse< ConsultCountVO>}
     * @author lx
     * @date 2021/12/22 15:49
     */
    @GetMapping(value = "/count/not-handle")
    @ApiOperation(value = "获取医生未处理【待接诊和问诊中】的问诊个数", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ucDoctorId", value = "医生用户中心id", required = true, paramType = "query", dataType = "Long")
    })
    public CommonResponse<ConsultCountVO> countDoctorNotHandleConsult() {
        return iCureConsultService.countDoctorNotHandleConsult();
    }

    /**
     * 患者发起问诊
     *
     * @param dto
     * @return
     */
    @PostMapping("/patient/start")
    @ApiOperation(value = "患者发起问诊", httpMethod = "POST")
    public CommonResponse<SimpleCureConsultVO> patientStartConsult(@RequestBody @Valid PatientStartConsultDTO dto) {
        dto.setUcPatientId(UserUtil.getUserId());
        return iCureConsultService.patientStartConsult(dto);
    }

    @GetMapping("/patient/reduceConsultTimes")
    @ApiOperation(value = "患者发送消息扣减问诊次数", httpMethod = "GET")
    public CommonResponse<Long> reduceConsultTimes(@RequestParam("consultId") Long consultId,
                                                   @RequestParam("groupId") String groupId,
                                                   @RequestParam("ucDoctorId") Long ucDoctorId) {
        return CommonResponse.success(iCureConsultService.reduceConsultTimes(consultId, groupId, ucDoctorId));
    }

    @PostMapping("/doctor/giftConsultTimes")
    @ApiOperation(value = "医生赠送问诊次数", httpMethod = "GET")
    public CommonResponse<Void> giftConsultTimes(@RequestBody GiftConsultTimesReq giftConsultTimesReq) {
        iCureConsultService.giftConsultTimes(giftConsultTimesReq);
        return CommonResponse.success();
    }

    /**
     * 患者获取问诊类型和诊费
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/patient/consultFees")
    @ApiOperation(value = "患者获取问诊类型和诊费", httpMethod = "GET")
    public CommonResponse<List<ConsultFeesVO>> getPatientConsultFees(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                     @RequestParam("patientId") Long patientId) {
        return iCureConsultService.getPatientConsultFees(ucDoctorId, patientId);
    }

    /**
     * 分页获取问诊列表【附带问诊评价信息】
     *
     * @param current     当前页
     * @param size        每页显示条数
     * @param ucDoctorId
     * @param ucPatientId
     * @return {@link CommonResponse< PageResult< ConsultEvaluationVO>>}
     * @author lx
     * @date 2022/4/21 14:25
     */
    @GetMapping("/page/eval")
    @ApiOperation(value = "【医助】分页获取问诊列表【附带问诊评价信息】", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "当前页", required = false, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "size", value = "每页显示条数", required = false, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "ucDoctorId", value = "医生用户中心id", required = true, paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "ucPatientId", value = "患者用户中心id", required = true, paramType = "query", dataType = "Long")
    })
    public CommonResponse<PageResult<ConsultEvaluationVO>> pageConsultWithEval(
            @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
            @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
            @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
            @RequestParam(value = "ucPatientId") Long ucPatientId) {
        return iCureConsultService.pageConsultWithEval(current, size, ucDoctorId, ucPatientId);
    }

    /**
     * 查询问诊状态及群组id
     *
     * @param consultId 问诊id
     * @return
     */
    @GetMapping("/getCureConsultInfo")
    @ApiOperation(value = "查询问诊状态及群组id", httpMethod = "GET")
    public CommonResponse<CureConsultInfoVO> getCureConsultInfo(@RequestParam("consultId") Long consultId) {
        return iCureConsultService.getCureConsultInfo(consultId);
    }

    /**
     * 获取医生出诊时间及已预约人数接口
     *
     * @param doctorId
     * @param queryType
     * @return
     */
    @GetMapping("/getFutureVisitAndNumInfo")
    @ApiOperation(value = "获取医生出诊时间及已预约人数接口", httpMethod = "GET")
    public CommonResponse<List<ReserveDateCountVO>> getFutureVisitAndNumInfo(@RequestParam("doctorId") Long doctorId, @RequestParam("queryType") Integer queryType) {
        return iCureConsultService.getFutureVisitAndNumInfo(doctorId, queryType);
    }

    /**
     * 获取医生出诊时间及已预约人数接口
     *
     * @param doctorId
     * @param queryType
     * @return
     */
    @GetMapping("v2/getFutureVisitAndNumInfo")
    @ApiOperation(value = "获取医生出诊时间及已预约人数接口V2", httpMethod = "GET")
    public CommonResponse<List<ReserveDateCountVO>> getFutureVisitAndNumInfV2(@RequestParam("doctorId") Long doctorId,
                                                                              @RequestParam("queryType") Integer queryType,
                                                                              @RequestParam(value = "hospitalId", required = false) Long hospitalId) {
        return iCureConsultService.getFutureVisitAndNumInfoV2(doctorId, queryType, hospitalId);
    }


    /**
     * 医生端，获取问诊统计信息
     *
     * @param request 请求
     * @return {@link CommonResponse}<{@link PageResult}<{@link ConsultDoctorStatisticsVO}>>
     */
    @PostMapping("/doctor/statistics")
    @ApiOperation(value = "获取医生的问诊统计信息", httpMethod = "POST")
    public CommonResponse<PageResult<ConsultDoctorStatisticsVO>> getConsultDoctorStatistics(@RequestBody ConsultDoctorStatisticsRequest request) {
        return iCureConsultService.getConsultDoctorStatistics(request);
    }


    @PostMapping("/doctor/latest")
    @ApiOperation(value = "获取最近一次处方医生信息", httpMethod = "GET")
    public Result<LatestDoctorVO> getLatestDoctor() {
        return iCureConsultService.getLatestDoctor(UserUtil.getUserId());
    }


    /**
     * 患者导诊导医，创建导诊群，让医助协助患者绑定医生
     * 如果该患者已绑定医生，直接返回医患群信息
     * 如果该患者未绑定医生，创建患者导诊群，顺带发送欢迎语消息，最后返回导诊群信息，
     *
     * @param medicalGuideDTO 医疗指导dto
     * @return {@link Result}<{@link ConsultGroupInfoVO}>
     */
    @PostMapping("/patient/medical-guide")
    @ApiOperation(value = "患者导诊导医", httpMethod = "POST")
    public Result<ConsultGroupInfoVO> patientMedicalGuide(@RequestBody @Valid MedicalGuideDTO medicalGuideDTO) {
        return iCureConsultService.patientMedicalGuide(medicalGuideDTO);
    }


    /**
     * 三方合作业务支付成功后获取医患群聊id
     * 若不存在，则查询支付状态，诊费支付成功则重试创建群聊
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/getGroupId")
    @ApiOperation(value = "根据问诊获取医患群聊id", httpMethod = "GET")
    public Result getGroupIdByConsult(@RequestParam Long ucDoctorId) {
        return iCureConsultService.getGroupIdByConsult(ucDoctorId);
    }


    @GetMapping("/getByConsultId")
    @ApiOperation(value = "根据问诊id获取问诊咨询记录", httpMethod = "GET")
    public Result<CureConsult> getByConsultId(@RequestParam("consultId") Long consultId) {
        return Result.success(iCureConsultService.getByConsultId(consultId));
    }


    /**
     * 问诊后付费方式需要同步问诊记录
     */
    @GetMapping("/generateConsultRecord")
    @ApiOperation(value = "生成问诊记录", httpMethod = "GET")
    public Result<Void> generateConsultRecord(@RequestBody SyncCureOrderRequest syncCureOrderRequest) {
        iCureConsultService.generateConsultRecord(syncCureOrderRequest);
        return Result.success();
    }

    /**
     * 首次问诊推送量表
     */
    @Deprecated
    @PostMapping("/firstConsultationPushScale")
    @ApiOperation(value = "首次问诊推送量表（测试推送量表）", httpMethod = "POST")
    public Result<Void> firstConsultationPushScale(@RequestBody ConsultationPushScaleRequest consultationPushScaleRequest) {
        iCureConsultService.firstConsultationPushScale(consultationPushScaleRequest);
        return Result.success();
    }

    @PostMapping("/getDoctorCureRecordQuantity")
    @ApiOperation("获取医生问诊记录数量信息")
    public Result<DoctorCureRecordQuantityVO> getDoctorCureRecordQuantity(@RequestBody DoctorCureRecordReq doctorCureRecordReq) throws Exception {
        return Result.success(iCureConsultService.getDoctorCureRecordQuantity(doctorCureRecordReq));
    }

    @PostMapping("/pageQueryDoctorCureRecord")
    @ApiOperation("获取医生问诊记录")
    public Result<PageResult<DoctorCureRecordInfoVO>> pageQueryDoctorCureRecord(@RequestBody DoctorCureRecordReq doctorCureRecordReq) throws Exception {
        return Result.success(iCureConsultService.pageQueryDoctorCureRecord(doctorCureRecordReq));
    }

    @PostMapping("/getConsultOrderInfoList")
    @ApiOperation("获取问诊订单记录")
    public Result<List<CureConsultOrderVO>> getConsultOrderInfoList(@RequestBody List<Long> consultIdList) {
        return Result.success(iCureConsultService.getConsultOrderInfoList(consultIdList));
    }

    @GetMapping("/getConsultOrderInfo")
    @ApiOperation("获取问诊订单记录")
    public Result<ConsultOrderCheckInfo> getConsultOrderInfo(@RequestParam("orderSn") String orderSn) {
        return Result.success(iCureConsultService.getConsultOrderInfo(orderSn));
    }

    @GetMapping("/init/consult/reservation/info")
    @ApiOperation("初始化获取预约信息")
    public Result<InitConsultReservationInfoVO> getInitConsultReservationInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("consultType") Integer consultType) {
        return Result.success(iCureConsultService.getInitConsultReservationInfo(ucDoctorId, UserUtil.getUserId(), consultType));
    }

    @PostMapping("/phone/consult/timer")
    @ApiOperation("电话问诊计时")
    public Result<Long> phoneConsultTimer(@RequestBody PhoneConsultTimerDTO phoneConsultTimerDTO) {
        return Result.success(iCureConsultService.phoneConsultTimer(phoneConsultTimerDTO));
    }

    @PostMapping("/phone/consult/callback")
    @ApiOperation("电话问诊回调业务处理")
    public Result<Boolean> phoneConsultCallback(@RequestBody PhoneConsultCallBackDTO phoneConsultCallbackDTO) {
        return Result.success(iCureConsultService.phoneConsultCallback(phoneConsultCallbackDTO));
    }

    @GetMapping("/phone/consult/check")
    @ApiOperation("电话问诊拨号前校验是否还有通话时长")
    public Result<Boolean> phoneConsultCheck(@RequestParam("consultId") Long consultId) {
        return Result.success(iCureConsultService.phoneConsultCheck(consultId));
    }

    @GetMapping("/inviteVideoConference")
    @ApiOperation("邀请视频会议")
    public Result<Void> inviteVideoConference(@RequestParam("consultId") Long consultId) {
        Integer role = UserUtil.getRole();
        iCureConsultService.inviteVideoConference(consultId, role);
        return Result.success();
    }

    @GetMapping("/getConsultDurationInfo")
    @ApiOperation("获取问诊时长信息")
    public Result<ConsultDurationInfoResponse> getConsultDurationInfoById(@RequestParam("consultId") Long consultId) {
        return Result.success(iCureConsultService.getConsultDurationInfoById(consultId));
    }
}