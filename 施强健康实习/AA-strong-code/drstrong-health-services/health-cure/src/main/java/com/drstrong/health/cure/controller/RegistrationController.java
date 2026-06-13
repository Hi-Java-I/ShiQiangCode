package com.drstrong.health.cure.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.ReservedConfirmV2Request;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.*;
import com.drstrong.health.cure.constants.RegistrationConstant;
import com.drstrong.health.cure.dto.request.*;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.UnRevisitReasonEnum;
import com.drstrong.health.cure.request.RecordUnRevisitReasonRequest;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.cure.vo.doctor.DoctorVO;
import com.drstrong.health.cure.vo.reserve.*;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/2
 */
@Slf4j
@RestController
@Api(tags = "线下挂号")
@RequestMapping("/cure/reserve")
public class RegistrationController {

    @Autowired
    ICureReserveOrderService cureReserveOrderService;


    //---- 医生助手 ----
    @GetMapping("/operation/log")
    @ApiOperation(value = "查询预约单操作日志", httpMethod = "GET")
    public CommonResponse<List<CureReserveLogs>> reserveOperationLog(@RequestParam("reserveSn") String reserveSn) {
        return CommonResponse.success(cureReserveOrderService.reserveOperationLog(reserveSn));
    }

    @GetMapping("/listDays")
    @ApiOperation(value = "查询预约时间列表", httpMethod = "GET")
    public CommonResponse<List<String>> getReserveOrderDays(CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        return CommonResponse.success(cureReserveOrderService.getReserveOrderDays(cureReserveOrderNewRequest));
    }

    @GetMapping("/listDays/new")
    @ApiOperation(value = "查询预约时间列表", httpMethod = "GET")
    public CommonResponse<List<String>> getReserveOrderDaysNew(CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        if ((ObjectUtil.isNull(cureReserveOrderNewRequest.getPatientId()) || ObjectUtil.equals(0L, cureReserveOrderNewRequest.getPatientId()))
                && (ObjectUtil.isNull(cureReserveOrderNewRequest.getUcPatientId()) || ObjectUtil.equals(0L, cureReserveOrderNewRequest.getUcPatientId()))) {
            return CommonResponse.success(Lists.newArrayList());
        }
        return CommonResponse.success(cureReserveOrderService.getReserveOrderDays(cureReserveOrderNewRequest));
    }

    @GetMapping("/listDaysAndStates")
    @ApiOperation(value = "查询预约时间列表返回预约状态", httpMethod = "GET")
    public CommonResponse<List<CureReserveDaysAndStatesVO>> getReserveOrderDaysAndStates(CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        return CommonResponse.success(cureReserveOrderService.getReserveOrderDaysAndStates(cureReserveOrderNewRequest));
    }

    /**
     * 预约列表
     *
     * @param pageNo
     * @param pageSize
     * @param cureReserveOrderRequest
     * @return
     */
    @GetMapping("/list")
    @ApiOperation(value = "预约列表", httpMethod = "GET")
    public CommonResponse<PageResult<CureReserveOrderVO>> list(@RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo,
                                                               @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize,
                                                               CureReserveOrderRequest cureReserveOrderRequest) {
        return CommonResponse.success(cureReserveOrderService.queryPage(pageNo, pageSize, cureReserveOrderRequest));
    }

    /**
     * 预约列表
     *
     * @param pageNo
     * @param pageSize
     * @param cureReserveOrderNewRequest
     * @return
     */
    @GetMapping("/v2/list")
    @ApiOperation(value = "新版预约列表", httpMethod = "GET")
    public CommonResponse<PageResult<CureReserveOrderNewVO>> listNew(@RequestParam(value = "doctorUcId", required = false) Long doctorUcId,
                                                                     @RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo,
                                                                     @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize,
                                                                     @RequestParam(value = "patientProfileId", required = false)Long patientProfileId,
                                                                     CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        if (Objects.nonNull(doctorUcId) && doctorUcId > 0L) {
            cureReserveOrderNewRequest.setUcDoctorId(doctorUcId);
        }
        return CommonResponse.success(cureReserveOrderService.queryPageNew(pageNo, pageSize, cureReserveOrderNewRequest, patientProfileId));
    }

    @GetMapping("/v2/list/new")
    @ApiOperation(value = "新版预约列表", httpMethod = "GET")
    public CommonResponse<PageResult<CureReserveOrderNewVO>> listNewV2(@RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo,
                                                                     @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize,
                                                                     @RequestParam(value = "patientProfileId", required = false)Long patientProfileId,
                                                                     CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        if ((ObjectUtil.isNull(cureReserveOrderNewRequest.getPatientId()) || ObjectUtil.equals(0L, cureReserveOrderNewRequest.getPatientId()))
                && (ObjectUtil.isNull(cureReserveOrderNewRequest.getUcPatientId()) || ObjectUtil.equals(0L, cureReserveOrderNewRequest.getUcPatientId()))) {
            return CommonResponse.success(new PageResult<>(Lists.newArrayList(), 0, pageSize, pageNo));
        }
        return CommonResponse.success(cureReserveOrderService.queryPageNew(pageNo, pageSize, cureReserveOrderNewRequest, patientProfileId));
    }

    /**
     * 预约详情
     *
     * @param reserveId
     * @return
     */
    @GetMapping("/v2/detail")
    @ApiOperation(value = "预约详情", httpMethod = "GET")
    public CommonResponse<CureReserveOrderNewVO> detailNew(@RequestParam(value = "reserveId") Long reserveId) {
        return CommonResponse.success(cureReserveOrderService.detailNew(reserveId));
    }

    /**
     * 预约详情
     *
     * @param reserveId
     * @return
     */
    @GetMapping("/detail")
    @ApiOperation(value = "预约详情", httpMethod = "GET")
    public CommonResponse<CureReserveOrderVO> detail(@RequestParam(value = "reserveId", required = false) Long reserveId) {
        return CommonResponse.success(cureReserveOrderService.detail(reserveId));
    }

    /**
     * 创建私聊 bd,患者
     */
    @PostMapping("/creatPrivate")
    @ApiOperation(value = "创建私聊 bd,患者", httpMethod = "POST")
    public CommonResponse<String> creatPrivate(@RequestParam(value = "bdUserId", required = false) Long bdUserId,
                                                           @RequestParam(value = "ucPatientId") Long ucPatientId,
                                                           @RequestParam(value = "ucDoctorId") Long ucDoctorId
    ) {
        return CommonResponse.success(cureReserveOrderService.creatPrivate(bdUserId,ucPatientId,ucDoctorId));
    }

    /**
     * 跳转预约详情
     *
     * @param reserveSn
     * @return
     */
    @GetMapping("/jumpDetails")
    @ApiOperation(value = "跳转预约详情", httpMethod = "GET")
    public CommonResponse<CureReserveOrderVO> jumpDetails(@RequestParam(value = "reserveSn", required = false) String reserveSn) {
        return CommonResponse.success(cureReserveOrderService.jumpDetails(reserveSn));
    }

    /**
     * 发起预约(医助用)
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/makeAnAppointment")
    @ApiOperation(value = "发起预约", httpMethod = "GET")
    public CommonResponse<Void> makeAnAppointment(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId,
                                                  @RequestParam("ucDoctorAssistantId") Long ucDoctorAssistantId,
                                                  @RequestParam("groupId") String groupId) {
        cureReserveOrderService.makeAnAppointment(ucDoctorId, ucPatientId, ucDoctorAssistantId, groupId);
        return CommonResponse.success();
    }

    /**
     * 发起预约(销售用)
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/makeAnAppointmentByBd")
    @ApiOperation(value = "发起预约", httpMethod = "GET")
    public CommonResponse<Void> makeAnAppointmentByBd(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                      @RequestParam("ucPatientId") Long ucPatientId,
                                                      @RequestParam("ucUserId") Long ucUserId,
                                                      @RequestParam("groupId") String groupId) {
        cureReserveOrderService.makeAnAppointmentByBd(ucDoctorId, ucPatientId, ucUserId, groupId);
        return CommonResponse.success();
    }

    //---- 患者端小程序 ----

    /**
     * 获取预约基本信息
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    @GetMapping("/baseInfo")
    @ApiOperation(value = "获取预约基本信息", httpMethod = "GET")
    public CommonResponse<ReserveBaseInfoVO> baseInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        return CommonResponse.success(cureReserveOrderService.baseInfo(ucDoctorId, ucPatientId));
    }

    /**
     * 我的挂号
     *
     * @param pageNo
     * @param pageSize
     * @param ucPatientId
     * @return
     */
    @GetMapping("/myRegistration")
    @ApiOperation(value = "我的挂号", httpMethod = "GET")
    public CommonResponse<PageResult<AppointmentCardVO>> myRegistration(@RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo,
                                                                        @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize,
                                                                        @RequestParam(value = "patientProfileId", required = false) Long patientProfileId,
                                                                        @RequestParam(value = "ucPatientId") Long ucPatientId) {
        IPage<AppointmentCardVO> appointmentCardVOS = cureReserveOrderService.myRegistration(pageNo, pageSize, ucPatientId, patientProfileId);
        PageResult<AppointmentCardVO> pageResult = new PageResult<AppointmentCardVO>(appointmentCardVOS.getRecords(), (int) appointmentCardVOS.getTotal(), pageSize, pageNo);
        return CommonResponse.success(pageResult);
    }

    /**
     * 提交预约单 - 新
     *
     * @param cureReserveSubmitRequest
     * @return
     */
    @PostMapping("/v2/submit")
    @ApiOperation(value = "提交预约单-新", httpMethod = "POST")
    public CommonResponse<CureReserveOrder> submitNew(@RequestBody CureReserveSubmitRequest cureReserveSubmitRequest) {
        log.info("RegistrationController[]submitNew[]cureReserveSubmitRequest:{}", cureReserveSubmitRequest);
        return cureReserveOrderService.submitNew(cureReserveSubmitRequest);
    }

    /**
     * 提交预约单
     *
     * @param cureReserveSubmitRequest
     * @return
     */
    @PostMapping("/submit")
    @ApiOperation(value = "提交预约单", httpMethod = "POST")
    public CommonResponse<CureReserveOrder> submit(@RequestBody CureReserveSubmitRequest cureReserveSubmitRequest) {
        log.info("RegistrationController[]submit[]cureReserveSubmitRequest:{}", cureReserveSubmitRequest);
        return cureReserveOrderService.submit(cureReserveSubmitRequest);
    }

    /**
     * 查询卡片是否可修改复诊日期
     *
     * @param cureReserveConfirmRequest
     * @return
     */
    @PostMapping("/checkReversedConfirm")
    @ApiOperation(value = "查询卡片是否可修改复诊日期", httpMethod = "POST")
    public CommonResponse<Boolean> checkReversedConfirm(@RequestBody ReservedConfirmRequest cureReserveConfirmRequest) {
        return cureReserveOrderService.checkReversedConfirm(cureReserveConfirmRequest);
    }

    /**
     * 医生和患者确认复诊信息接口
     * 确定复诊日期，confirmed为true；修改复诊日期，confirmed为false需要传新复诊日期；无需复诊confirmed为false，isCancel为true
     *
     * @param cureReserveConfirmRequest
     * @return
     */
    @PostMapping("/reversedConfirm")
    @ApiOperation(value = "医生和患者确认复诊信息接口",httpMethod="POST")
    public CommonResponse<Boolean> reversedConfirm(@RequestBody ReservedConfirmRequest cureReserveConfirmRequest) {
        return CommonResponse.success(cureReserveOrderService.reversedConfirm(cureReserveConfirmRequest, true));
    }

    @PostMapping("/reversedConfirmBatch")
    @ApiOperation(value = "医生和患者确认复诊信息接口(批量)",httpMethod="POST")
    public CommonResponse<Boolean> reversedConfirmBatch(@RequestBody List<ReservedConfirmV2Request> cureReserveConfirmListRequest) throws BusinessException {
        try {
            cureReserveOrderService.reversedConfirmBatch(cureReserveConfirmListRequest);
        }catch (Exception e){
            return CommonResponse.fail(e.getMessage());
        }
        return CommonResponse.success();
    }

    //---- 销售端 ----

    /**
     * 获取预约卡片信息
     *
     * @param cureReserveAssistantRequest
     * @return
     */
    @PostMapping("/appointmentCard")
    @ApiOperation(value = "获取预约卡片信息", httpMethod = "POST")
    public CommonResponse<PageResult<AppointmentCardVO>> appointmentCard(@RequestBody CureReserveAssistantRequest cureReserveAssistantRequest) {
        IPage<AppointmentCardVO> appointmentCardVOS = cureReserveOrderService.appointmentCard(cureReserveAssistantRequest);
        PageResult<AppointmentCardVO> pageResult = new PageResult<AppointmentCardVO>(appointmentCardVOS.getRecords(), (int) appointmentCardVOS.getTotal(), cureReserveAssistantRequest.getPageSize(), cureReserveAssistantRequest.getPageNo());
        return CommonResponse.success(pageResult);
    }

    @PostMapping("/patientLastAppointmentCard")
    @ApiOperation(value = "患者最新复诊预约", httpMethod = "POST")
    public CommonResponse<AppointmentCardVO> getPatientLastAppointmentCard(@RequestBody CureReserveAssistantRequest cureReserveAssistantRequest) {
        return CommonResponse.success(cureReserveOrderService.getPatientLastAppointmentCard(cureReserveAssistantRequest));
    }

    @PostMapping("/patientLastCureForNewRule")
    @ApiOperation(value = "患者最新复诊预约，全病程1.5大逻辑，先根据查询出最近预约单原则", httpMethod = "POST")
    public CommonResponse<AppointmentCardVO> patientLastCureForNewRule(@RequestBody CureReserveAssistantRequest cureReserveAssistantRequest) {
        return CommonResponse.success(cureReserveOrderService.patientLastCureForNewRule(cureReserveAssistantRequest));
    }

    /**
     * 获取预约数量
     *
     * @param cureReserveAssistantRequest
     * @return
     */
    @PostMapping("/total")
    @ApiOperation(value = "获取预约数量", httpMethod = "POST")
    public CommonResponse<ReserveCountVO> total(@RequestBody CureReserveAssistantRequest cureReserveAssistantRequest) {
        return CommonResponse.success(cureReserveOrderService.total(cureReserveAssistantRequest));
    }

    /**
     * 确认预约
     *
     * @param reserveId
     * @return
     */
    @GetMapping("/confirm")
    @ApiOperation(value = "确认预约", httpMethod = "GET")
    public CommonResponse confirm(@RequestParam(value = "reserveId") Long reserveId,
                                  @RequestParam(value = "erpId") String erpId) {
        cureReserveOrderService.updateState(reserveId, erpId, RegistrationConstant.CONFIRM);
        return CommonResponse.success();
    }

    /**
     * 取消预约
     *
     * @param reserveId
     * @return
     */
    @GetMapping("/cancel")
    @ApiOperation(value = "取消预约", httpMethod = "GET")
    public CommonResponse cancel(@RequestParam(value = "reserveId") Long reserveId,
                                 @RequestParam(value = "erpId") String erpId) {
        cureReserveOrderService.updateState(reserveId, erpId, RegistrationConstant.CANCEL);
        return CommonResponse.success();
    }

    /**
     * 可预约列表
     *
     * @param ucPatientId
     * @return
     */
    @GetMapping("/valid/doctorList")
    @ApiOperation(value = "可预约列表", httpMethod = "GET")
    public CommonResponse validDoctorList(@RequestParam(value = "ucPatientId") Long ucPatientId)  {
        List<DoctorVO> doctorVOS = cureReserveOrderService.validDoctorList(ucPatientId);
        return CommonResponse.success(doctorVOS);
    }

    /**
     *  挂号人数限制
     *
     * @param cureReserveSubmitRequest
     * @return
     */
    @PostMapping("/numberLimit")
    @ApiOperation(value = "挂号人数限制", httpMethod = "POST")
    public CommonResponse<Void> numberLimit(@RequestBody CureReserveSubmitRequest cureReserveSubmitRequest) {
        return cureReserveOrderService.numberLimit(cureReserveSubmitRequest);
    }

    /**
     * 线下挂号预约状态变更
     *
     * @param changeRequest
     * @return
     */
    @PostMapping("/updateCureReserveStatus")
    @ApiOperation(value = "线下挂号预约状态变更", httpMethod = "POST")
    public CommonResponse<UpdateResultVO> updateCureReserveStatus(@RequestBody @Valid CureReserveStatusChangeRequest changeRequest) {
        return cureReserveOrderService.updateCureReserveStatus(changeRequest);
    }

    /**
     * 预约状态校验
     *
     * @param reserveId
     * @param reserveState
     * @return
     */
    @GetMapping("/statusCheck")
    @ApiOperation(value = "预约状态校验", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "reserveId", value = "线下预约挂号id", required = true, paramType = "query", dataType = "Long"),
            @ApiImplicitParam(name = "reserveState", value = "预约状态 0：待确认 1：已完成  2：已取消 3：待接诊 4：待开方", required = true,
                    paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "operatorType", value = "操作类型: 0: 修改预约 1: 确认预约单  2: 取消预约单  3: 确认未就诊  " +
                    "4: 确认已就诊  5: 无需开方  6: 开具处方  ReserveOperationEnum枚举类", required = true, paramType = "query", dataType = "Integer")
    })
    public CommonResponse<ReserveCheckStatusVO> reserveStateCheck(@RequestParam(value = "reserveId") Long reserveId,
                                                                  @RequestParam(value = "reserveState") Integer reserveState,
                                                                  @RequestParam(value = "operatorType") Integer operatorType) {
        return cureReserveOrderService.reserveStateCheck(reserveId, reserveState, operatorType);
    }

    /**
     * 修改预约时间
     *
     * @param updateRequest
     * @return
     */
    @PostMapping("/updateCureReserveTime")
    @ApiOperation(value = "修改预约时间", httpMethod = "POST")
    public CommonResponse<Void> updateCureReserveTime(@RequestBody @Valid CureReserveUpdateRequest updateRequest) {
        return cureReserveOrderService.updateCureReserveTime(updateRequest);
    }

    /**
     * 预约记录搜索
     * @param request
     * @return
     */
    @PostMapping("/queryReserveList")
    @ApiOperation(value = "预约记录搜索", httpMethod = "POST")
    public CommonResponse<PageResult<ReserveListVO>> queryReserveList(@RequestBody QueryCureReserveRequest request) {
        return CommonResponse.success(cureReserveOrderService.queryReserveList(request));
    }

    //---- 外部调用 ----
    /**
     * 复诊预约单核销
     *
     * @Date 2024/4/8
     * @param request
     * @return com.drstrong.health.common.model.CommonResponse<java.lang.Void>
    **/
    @PostMapping("/cancelReserve")
    @ApiOperation(value = "复诊预约单核销",httpMethod = "POST")
    public CommonResponse<Void> cancelReserve(@RequestBody CancelCureReserveRequest request){
        return cureReserveOrderService.cancelReserve(request);
    }

    @PostMapping("/cancelReserveByWorkOrder")
    @ApiOperation(value = "工单核销复诊预约单",httpMethod = "POST")
    public CommonResponse<Void> cancelReserveByWorkOrder(@RequestBody CancelCureReserveByWorkOrderRequest request){
        return cureReserveOrderService.cancelReserveByWorkOrder(request);
    }

    /**
     * 根据业务id（business_source_id）查询复诊预约单信息
     *
     * @Date 2024/4/12
     * @param businessSourceId
     **/
    @GetMapping("/getCureReserveByBusinessSourceId")
    @ApiOperation(value = "根据业务id查询复诊预约单信息",httpMethod = "GET")
    public CommonResponse<CureReserveOrderVO> getCureReserveByBusinessSourceId(@RequestParam(value = "businessSourceId") String businessSourceId){
        return CommonResponse.success(cureReserveOrderService.getCureReserveByBusinessSourceId(businessSourceId));
    }

    /**
     * 根据orderSn查询预约单列表信息
     *
     * @param orderSn
     **/
    @GetMapping("/getReserveListInfoByOrderSn")
    @ApiOperation(value = "根据orderSn查询预约单列表信息", httpMethod = "GET")
    public CommonResponse<List<CureReserveInfoResponse>> getReserveListInfoByOrderSn(@RequestParam(value = "orderSn") String orderSn) {
        return CommonResponse.success(cureReserveOrderService.getReserveListInfoByOrderSn(orderSn));
    }

    /**
     * 获取所有患者未复诊原因枚举值
     *
     **/
    @GetMapping("/getAllUnRevisitReason")
    @ApiOperation(value = "获取所有患者未复诊原因枚举值", httpMethod = "GET")
    public CommonResponse<List<UnRevisitReasonEnum>> getAllUnRevisitReason() {
        return CommonResponse.success(cureReserveOrderService.getAllUnRevisitReason());
    }

    /**
     * 记录患者未复诊原因
     *
     **/
    @PostMapping("/recordUnRevisitReason")
    @ApiOperation(value = "获取所有患者未复诊原因枚举值", httpMethod = "POST")
    public CommonResponse<Boolean> recordUnRevisitReason(@RequestBody RecordUnRevisitReasonRequest request) {
        return CommonResponse.success(cureReserveOrderService.recordUnRevisitReason(request));
    }

    @GetMapping("/getCureReserveByBusinessTypeAndId")
    @ApiOperation(value = "根据业务id和类型查询复诊预约单", httpMethod = "GET")
    public CommonResponse<CureReserveOrderVO> getCureReserveByBusinessTypeAndId(@RequestParam("cureReserveResouceType") Integer cureReserveResouceType, @RequestParam("cureReserveResouceId") String cureReserveResouceId) {
        return CommonResponse.success(cureReserveOrderService.getCureReserveByBusinessTypeAndId(cureReserveResouceType, cureReserveResouceId));
    }


    @GetMapping("/getCureReserveId")
    @ApiOperation(value = "查询复诊预约单", httpMethod = "GET")
    public CommonResponse<Long> getCureReserveId(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        return CommonResponse.success(cureReserveOrderService.getCureReserveId(ucPatientId == null ? UserUtil.getUserId() : ucPatientId, ucDoctorId));
    }

    @GetMapping("/queryPopWindow")
    @ApiOperation(value = "查询弹窗接口", httpMethod = "GET")
    public Result<ReserveQueryPopWindowVO> queryPopWindow(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId,
                                                          @RequestParam(value = "patientId", required = false) Long patientId,
                                                          @RequestParam("ucDoctorId") Long ucDoctorId,
                                                          @RequestParam("doctorId") Long doctorId,
                                                          @RequestParam("operationType") Integer operationType) {
        return Result.success(cureReserveOrderService.queryPopWindow(ucPatientId, patientId, ucDoctorId, doctorId, operationType));
    }

    @GetMapping("/queryExistCureReserve")
    @ApiOperation(value = "提交预约单前置弹窗", httpMethod = "GET")
    public Result<ReserveQueryExistVO> queryExistCureReserve(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId,
                                                             @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                             @RequestParam(value = "reserveDate", required = false) String reserveDate) {
        return Result.success(cureReserveOrderService.queryExistCureReserve(ucPatientId, ucDoctorId, reserveDate));
    }

    @GetMapping("/queryCureReserveVO")
    @ApiOperation(value = "查询取消弹窗", httpMethod = "GET")
    public Result<ReserveQueryExistVO> queryCureReserveVO(@RequestParam(value = "ucPatientId", required = false) Long ucPatientId,
                                                          @RequestParam(value = "patientId", required = false) Long patientId,
                                                          @RequestParam(value = "ucDoctorId") Long ucDoctorId) {

        return Result.success(cureReserveOrderService.queryCureReserveVO(ucPatientId, patientId, ucDoctorId));
    }

    @PostMapping("/queryCureReserveTag")
    @ApiOperation(value="根据月份查询是否有预约单标签",httpMethod = "POST")
    public Result<List<CureReserveTagVO>> queryCureReserveTag(@RequestBody CureReserveOrderTagRequest cureReserveOrderTagRequest){

        return Result.success(cureReserveOrderService.queryCureReserveTag(cureReserveOrderTagRequest));
    }

    @GetMapping("/queryLimitAndDefaultDate")
    @ApiOperation(value = "查询预约单限制和系统推荐日期", httpMethod = "GET")
    public Result<CureReserveDateVO> queryLimitAndDefaultDate(@RequestParam(value = "reserveDate", required = false) String reserveDate) {
        return Result.success(cureReserveOrderService.queryLimitAndDefaultDate(reserveDate));
    }

    @GetMapping("/querySkipHolidayDate")
    @ApiOperation(value = "跳过限制日期", httpMethod = "GET")
    public Result<CureSkipReserveDateVO> querySkipHolidayDate(@RequestParam(value = "reserveDate", required = false) String reserveDate) {
        return Result.success(cureReserveOrderService.querySkipHolidayDate(reserveDate));
    }

    @GetMapping("/queryHolidayName")
    @ApiOperation(value = "获取节假日名称", httpMethod = "GET")
    public Result<CureHolidayNameVO> queryHolidayName(@RequestParam(value = "reserveDate", required = false) String reserveDate) {
        return Result.success(cureReserveOrderService.queryHolidayName(reserveDate));
    }

    @GetMapping("/getToConfirmedCureReserveInfoByPatIdDocId")
    @ApiOperation(value = "医患id查询待确认最新一条预约单，患者id《token》", httpMethod = "GET")
    Result<CureReserveInfoResponse> getToConfirmedCureReserveInfoByPatIdDocId( @RequestParam(value = "ucDoctorId") Long ucDoctorId){
        CureReserveInfoResponse cureReserveInfoResponse = cureReserveOrderService.getToConfirmedCureReserveInfoByPatIdDocId(ucDoctorId);
        return Result.success(cureReserveInfoResponse);
    }

    @GetMapping("/queryCureUnLimitRecently")
    @ApiOperation(value = "查询最近一次的预约单信息，无状态限制", httpMethod = "GET")
    public Result<CureReserveInfoResponse> queryCureUnLimitRecently(@RequestParam(value = "ucPatientId") Long ucPatientId, @RequestParam(value = "ucDoctorId") Long ucDoctorId, @RequestParam(value = "reserveStates", required = false) List<Integer> reserveStates) {
        return Result.success(cureReserveOrderService.queryCureUnLimitRecently(ucPatientId, ucDoctorId, reserveStates));
    }
}
