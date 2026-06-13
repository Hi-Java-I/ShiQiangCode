package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.response.*;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.strategy.expireOrder.ExpireOrderContext;
import com.drstrong.health.assistant.strategy.generateOrder.GenerateOrderContext;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.domain.vo.DoctorDaGroupVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.drstrong.health.imapi.domain.vo.PatientDaGroupVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/workOrder")
@Api(tags = "工单")
public class WorkOrderController {

    @Autowired
    IWorkOrderService workOrderService;

    @Autowired
    private GenerateOrderContext generateOrderContext;

    @Autowired
    private ExpireOrderContext expireOrderContext;

    @Value("${permission.userIds}")
    private String userIds;


    @PostMapping("/todo/list")
    @ApiOperation(value = "待办工单列表")
    public Result<PageResult<WorkOrderVO>> workOrderList(@RequestBody WorkOrderRequest workOrderRequest) {
        workOrderRequest.setUcAssistantId(UserUtil.getUserId());
        workOrderRequest.setRequestType(WorkOrderConstant.WORK_ORDER_REQUEST_LIST);
        return workOrderService.workOrderList(workOrderRequest);
    }

    @GetMapping("/orderStatus/list")
    @ApiOperation(value = "待办工单工单状态")
    public Result<List<OrderStatusVO>> orderStatusList() {
        return workOrderService.orderStatusList();
    }

    @GetMapping("/eventType/list")
    @ApiOperation(value = "待办工单代办类型")
    public Result<List<EventTypeVO>> eventTypeList() {
        return workOrderService.eventTypeList();
    }

    @PostMapping("/workbench/list")
    @ApiOperation(value = "工作台工单列表")
    public Result<PageResult<WorkOrderVO>> workbenchList(@RequestBody SimpleWorkOrderRequest simpleWorkOrderRequest) {
        simpleWorkOrderRequest.setUcAssistantId(UserUtil.getUserId());
        return workOrderService.workbenchList(simpleWorkOrderRequest);
    }

    @PostMapping("/workbench/get")
    @ApiOperation(value = "工作台工单列表")
    public Result<WorkOrderVO> workbenchList(@RequestBody WorkOrderRequest request) {
        return workOrderService.workOrderById(request);
    }

    @PostMapping("/workbench/count")
    @ApiOperation(value = "工作台工单列表数量")
    public Result<WorkOrderCountVO> workbenchCount(@RequestBody SimpleWorkOrderRequest simpleWorkOrderRequest) {
        simpleWorkOrderRequest.setUcAssistantId(UserUtil.getUserId());
        return workOrderService.workbenchCount(simpleWorkOrderRequest);
    }

    @GetMapping("/allotOrder")
    @ApiOperation(value = "分配工单")
    public Result<Void> allotOrder() {
        return workOrderService.allotOrderSupportBD();
//        return workOrderService.allotOrder();
    }


    @PostMapping("/testGenerateOrder")
    @ApiOperation(value = "测试生成工单接口")
    public Result<Void> testGenerateOrder(GenerateOrderRequest request) {
        return generateOrderContext.getStrategy(request.getEventId()).generateOrder(request);
    }

    @PostMapping("/testInvalidOrder")
    @ApiOperation(value = "测试失效工单接口")
    public Result<Void> testInvalidOrder(ExpireOrderRequest request) {
        return expireOrderContext.getStrategy(request.getEventId()).expireOrder(request);
    }

    @PostMapping("/pendingPatientChat")
    @ApiOperation(value = "待处理患者单聊")
    public Result<Void> pendingPatientChat(Long patientId, Long ucPatientId, String groupId) {
        return workOrderService.pendingChat(patientId, ucPatientId, groupId);
    }


    /**
     * 患者发送消息到导诊群时生成工单
     *
     * @param patientId   患者id
     * @param ucPatientId uc患者id
     * @param groupId     群组id
     * @return {@link Result}<{@link Void}>
     */
    @PostMapping("/generateMedicalGuideWorkOrder")
    @ApiOperation(value = "患者发送消息到导诊群时生成工单")
    public Result<Void> generateMedicalGuideWorkOrder(Long patientId, Long ucPatientId, String groupId) {
        return workOrderService.generateMedicalGuideWorkOrder(patientId, ucPatientId, groupId);
    }

    @PostMapping("/getMedicalGuideInfo")
    @ApiOperation("患者进入导诊群")
    public Result<MedicalGuideInfoVO> enterMedicalGuideGroup(@RequestParam("groupId") String groupId) {
        return workOrderService.enterMedicalGuideGroup(groupId);
    }

    @PostMapping("/medicalGuideCommunication")
    @ApiOperation("患者导诊群发送消息")
    public Result<MedicalGuideCommunicationVO> medicalGuideCommunication(@RequestBody MedicalGuideCommunicationReq medicalGuideCommunicationReq) {
        return workOrderService.medicalGuideCommunication(medicalGuideCommunicationReq);
    }

    @PostMapping("/generateMedicalGuideWorkOrder/byArtificial")
    @ApiOperation("患者选择人工医助服务生成工单")
    public Result<Void> generateMedicalGuideWorkOrderByArtificial(@RequestParam("patientId") Long patientId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("groupId") String groupId) {
        return workOrderService.generateMedicalGuideWorkOrderByArtificial(patientId, ucPatientId, groupId);
    }

    @PostMapping("/guideRecommendedInfo")
    @ApiOperation("获取导诊推荐信息")
    public Result<GuideRecommendedInfoVO> guideRecommendedInfo(@RequestParam("workOrderId") Long workOrderId) {
        return workOrderService.guideRecommendedInfo(workOrderId);
    }

    @GetMapping("/guideRecommendedDoctorInfo")
    @ApiOperation("获取导诊推荐医生信息")
    public Result<GuideRecommendedDoctorInfoVO> guideRecommendedDoctorInfo(@RequestParam("workOrderId") Long workOrderId) {
        return workOrderService.guideRecommendedDoctorInfo(workOrderId);
    }

    @GetMapping("/guideGroupId")
    @ApiOperation("获取导诊群聊信息")
    public Result<GuideGroupInfoVO> getGuideGroupId(@RequestParam(value = "doctorUcId", required = false) Long doctorUcId) {
        return Result.success(workOrderService.getGuideGroupId(doctorUcId), null);
    }

    @PostMapping("/handle")
    @ApiOperation(value = "立即处理工单/查询工单会话详情")
    public Result<HandleWorkOrderVO> handle(@RequestBody @Valid HandleOrderRequest request) {
        return workOrderService.handle(request);
    }

    @PostMapping("/finish")
    @ApiOperation(value = "结束处理工单")
    public Result<Integer> finish(@RequestBody @Valid HandleOrderRequest request) {
        return workOrderService.finish(request);
    }

    @PostMapping("/batch")
    @ApiOperation(value = "批量结束处理工单")
    public Result<Integer> batch(@RequestBody @Valid BatchHandleOrderRequest request) {
        if (CollectionUtils.isEmpty(request.getHandleOrderRequestList())){
            return Result.success();
        }
        // 判断是否需要跳出弹窗
        Integer needPush = workOrderService.checkFollowingPushByBach(request);
        if (!Objects.equals(needPush,0)){
            return Result.success(needPush);
        }
        for (HandleOrderRequest handleOrderRequest : request.getHandleOrderRequestList()){
            workOrderService.finish(handleOrderRequest);
        }
        return Result.success();
    }

    @PostMapping("/chatToPatient")
    @ApiOperation(value = "医助私聊患者")
    public Result<PatientDaGroupVO> chatToPatient(@RequestBody @Valid PatientDaChatRequest request) {
        return workOrderService.chatToPatient(request);
    }

    @PostMapping("/chatToDoctor")
    @ApiOperation(value = "医助私聊医生")
    public Result<DoctorDaGroupVO> chatToDoctor(@RequestBody @Valid DoctorDaChatRequest request) {
        return workOrderService.chatToDoctor(request);
    }

    @PostMapping("/queryRelationOrder")
    @ApiOperation(value = "工单在工作台中存在的关联工单")
    public Result<List<Long>> queryRelationOrder(@RequestBody @Valid QueryRelationOrderRequest request) {
        return workOrderService.queryRelationOrder(request);
    }

    @GetMapping("/queryTransferOrderInfo")
    @ApiOperation(value = "查询转交工单相关信息")
    public Result<TransferOrderInfoVO> queryTransferOrderInfo(QueryTransferOrderInfoRequest request) {
        return workOrderService.queryTransferOrderInfo(request);
    }

    @PostMapping("/transferOrder")
    @ApiOperation(value = "手动转交工单")
    public Result<TransferFlagVO> transferOrder(@RequestBody @Valid TransferOrderRequest request) {
        return workOrderService.transferOrder(request);
    }

    //todo 全部工单列表里面去除进入会话的入口，暂时不需要这个接口
    @GetMapping("/queryAllGroupId")
    @ApiOperation(value = "查询所有会话id")
    public Result<Set<String>> queryAllGroupId(@RequestParam(value = "workOrderSource",required = false) Integer workOrderSource) {
        return workOrderService.queryAllGroupId(UserUtil.getUserId(), workOrderSource);
    }

    @GetMapping("/queryDaHandleGroupIds")
    @ApiOperation(value = "查询健管处理中的所有groupIds")
    public Result<Set<String>> queryDaHandleGroupIds() {
        return workOrderService.queryDaHandleGroupIds();
    }

    //todo 全部工单列表里面去除进入会话的入口，暂时不需要这个接口
    @PostMapping("/queryGroupMembers")
    @ApiOperation(value = "根据群组id查询群组成员信息")
    public Result<GroupMemberVO> queryGroupMembers(@RequestBody @Valid QueryGroupMembersRequest request) {
        return workOrderService.queryGroupMembers(request);
    }

    @GetMapping("/permission")
    @ApiOperation(value = "查询所有账号的配置权限")
    public CommonResponse<List<String>> queryAllGroupId() {
        if(!StringUtils.isEmpty(userIds)){
            return CommonResponse.success(Arrays.asList(userIds.split(";")));
        }
        return CommonResponse.success();
    }

    @PostMapping("/helpBdWorkOrder")
    @ApiOperation(value = "BD协助工单生成")
    public Result<String> helpBdWorkOrder(@RequestBody DaFollowCreateEventRequest daFollowCreateEventRequest) {
        return workOrderService.helpBdWorkOrder(daFollowCreateEventRequest);
    }

    @PostMapping("/sendToAddFollowupDateCreateEvent")
    @ApiOperation(value = "待添加复诊日期工单生成")
    public Result<Boolean> sendToAddFollowupDateCreateEvent(@RequestBody ToAddFollowupDateCreateEventRequest request) {
        return Result.success(workOrderService.sendToAddFollowupDateCreateEvent(request));
    }

    @GetMapping("/queryWorkOrderRollbackInfo")
    @ApiOperation(value = "查询工单回滚信息")
    public Result<WorkOrderRollbackInfoVO> queryWorkOrderRollbackInfo() {
        return Result.success(workOrderService.queryWorkOrderRollbackInfo());
    }

    @PostMapping("/autoRollbackWorkOrder")
    @ApiOperation(value = "自动回滚工单")
    public Result<AutoChangeStatusVO> autoRollbackWorkOrder(@RequestBody AutoRollbackWorkOrderRequest request) {
        return Result.success(workOrderService.autoRollbackWorkOrder(request));
    }

    @PostMapping("/prescriptionRecomDenied")
    @ApiOperation(value = "推荐处方审核未通过工单生成")
    public Result<String> prescriptionRecomDeniedWorkOrder(@RequestBody PrescriptionDeniedEventRequest request) {
        return Result.success(workOrderService.prescriptionRecomDeniedWorkOrder(request));
    }

    @GetMapping("/deal/subStatus")
    @ApiOperation(value = "处理线上数据-弃用")
    public Result<Void> dealSubTaskStatus(@RequestParam(value = "orderIds",required = false) String orderIds) {
        workOrderService.dealSubTaskStatus(orderIds);
        return Result.success();
    }

    @GetMapping("/repar/guideInfo")
    public Result<Void> repairLatestGuideGroup(@RequestParam(value = "ucPatientId",required = false) Long ucPatientId) {
        workOrderService.repairLatestGuideGroup(ucPatientId);
        return Result.success();
    }

}
