package com.drstrong.health.assistant.controller.inner;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.bo.EfficacyEvaluationBO;
import com.drstrong.health.assistant.bo.EfficacyEvaluationNewBO;
import com.drstrong.health.assistant.bo.EfficacyFeedbackBO;
import com.drstrong.health.assistant.bo.SatisfactionEvaluationBO;
import com.drstrong.health.assistant.model.request.subTask.BatchDealSubTaskRequest;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.drstrong.health.assistant.constants.WorkOrderConstant.BD_BLACK_LIST;

/**
 * <p>
 * 内部接口
 * </p>
 *
 * @author zzw
 * @since 2022-10-14
 */
@RestController
@RequestMapping("/inner/doctor-assistant")
@Slf4j
public class InnerDoctorAssistantController {

    @Autowired
    private IWorkOrderService workOrderService;

    @Autowired
    private IDoctorListService doctorListService;

    @Autowired
    private IHelpPatientService helpPatientService;

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Resource
    private IWorkOrderService iWorkOrderService;

    @Resource
    private IRequireFollowWorkService requireFollowWorkService;

    @Resource
    private IBacklogService backlogService;


    /**
     * 随访工单取消
     *
     * @param follUpPlanId
     * @return
     */
    @PostMapping("/cancel/followupWorkOrder")
    public CommonResponse<Void> cancelFolloupWorkOrder(@RequestParam("follUpPlanId") Long follUpPlanId, @RequestParam("isRepeat") Integer isRepeat) {
        workOrderService.cancelFollowupPlanWorkOrder(follUpPlanId, isRepeat);
        return CommonResponse.success();
    }

    /**
     *  type 0 销售黑名单  1 健管黑名单
     * @param ucDoctorId
     * @param type
     * @return
     */
    @GetMapping("/checkDoctorBlackList")
    public CommonResponse<Boolean> checkDoctorBlackList(@RequestParam("ucDoctorId") Long ucDoctorId,@RequestParam(value = "type",required = false) Integer type) {
        if(Objects.isNull(type)){
            type=BD_BLACK_LIST;
        }
        return doctorListService.checkDoctorBlackList(ucDoctorId,type);
    }

    @PostMapping("/followupPlanConfirmedVanish")
    public CommonResponse<Boolean> followupPlanConfirmedVanish(@RequestParam("ucPatientId")Long ucPatientId) {
        return workOrderService.followupPlanConfirmedVanish(ucPatientId);
    }

    /**
     * 获取健管黑名单白
     * @return
     */
    @GetMapping("/getBlackList")
    public CommonResponse<List<Long>> getBlackList() {
        return CommonResponse.success(doctorListService.getBlackList());
    }

    /**
     * 查询最新的一条且包含处方的处理中工单
     * @return
     */
    @GetMapping("/queryLastPrescription")
    public CommonResponse<Void> queryLastPrescription(@RequestParam("patientId") Long patientId,
                                                      @RequestParam("doctorId") Long doctorId,
                                                      @RequestParam("assistantId") Long assistantId) {
        return workOrderService.queryLastPrescription(patientId,doctorId,assistantId);
    }

    /**
     * 患者提交疗效评价
     *
     * @return
     */
    @PostMapping("/patientSubmitEfficacyEvaluation")
    public CommonResponse<Boolean> patientSubmitEfficacyEvaluation(@RequestBody EfficacyEvaluationBO bo) {
        return CommonResponse.success(helpPatientService.patientSubmitEfficacyEvaluation(bo));
    }

    /**
     * 患者提交疗效评价
     *
     * @return
     */
    @PostMapping("/patientSubmitEfficacyEvaluationNew")
    public CommonResponse<Boolean> patientSubmitEfficacyEvaluationNew(@RequestBody EfficacyEvaluationNewBO bo) {
        return CommonResponse.success(helpPatientService.patientSubmitEfficacyEvaluationNew(bo));
    }

    /**
     * 患者提交疗效反馈
     *
     * @return
     */
    @PostMapping("/patientSubmitFeedback")
    public CommonResponse<Boolean> patientSubmitFeedback(@RequestBody EfficacyFeedbackBO bo) {
        return CommonResponse.success(helpPatientService.patientSubmitFeedback(bo));
    }

    /**
     * 患者提交满意度评价
     *
     * @return
     */
    @PostMapping("/patientSubmitSatisfactionEvaluation")
    public CommonResponse<Boolean> patientSubmitSatisfactionEvaluation(@RequestBody SatisfactionEvaluationBO bo) {
        return CommonResponse.success(helpPatientService.patientSubmitSatisfactionEvaluation(bo));
    }

    /**
     * 工单失效事件V2 不是自动完成事件  需要处理埋点
     * @since 健管数据赋能一期  2024-8-14
     * @param message
     */
    @PostMapping(value = "/commonInvalidWorkOrderV2")
    public CommonResponse<Void> commonInvalidWorkOrderV2(@RequestBody BizInvalidCommonMqMsg message) {
        log.info("内部接口调用 【{}】---【doctor-assistant服务】---【处理工单失效事件V2】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        doctorAssistantMqService.commonInvalidWorkOrderV2(message);
        log.info("内部接口调用 【{}】---【处理工单失效事件V2】---消费成功", message.getMessageId());
        return CommonResponse.success();
    }

    @PostMapping("/dealSubTask")
    @ApiOperation(value = "处理子工单状态留痕及日志")
    public Result<Void> dealSubTaskStatusByOrderId(@RequestBody BatchDealSubTaskRequest request) {
        log.info("处理子工单状态留痕及日志-BatchDealSubTaskRequest:{}", request);
        iWorkOrderService.dealSubTaskStatusByOrderId(request);
        return Result.success();
    }

    @PostMapping("/requireFollowSendMsgCallback")
    @ApiOperation(value = "接受IM发送需求跟踪系统消息的回调逻辑")
    public Result<Void> requireFollowSendMsgCallback(@RequestBody Map<String, Object> callback) {
        log.info("接受IM发送需求跟踪系统消息的回调逻辑-callback:{}", callback);
        String businessJSON = (String) callback.get("businessJSON");
        String msgId = (String) callback.get("msgId");
        requireFollowWorkService.requireFollowSendMsgCallback(businessJSON, msgId);
        return Result.success();
    }

    /**
     * 医生待办列表
     *
     * @param queryDoctorBacklogReq
     * @return
     */
    @PostMapping("/doctor/bcaklog/list")
    @ApiOperation(value = "医生待办列表")
    public Result<List<BacklogVO>> doctorBacklogList(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq) {
        return Result.success(backlogService.doctorBacklogInfo(queryDoctorBacklogReq));
    }

    /**
     * 医生待办列表(分页)
     *
     * @param queryDoctorBacklogReq
     * @return
     */
    @PostMapping("/doctor/bcaklog/page")
    @ApiOperation(value = "医生待办列表")
    public Result<PageResult<BacklogVO>> pageQueryDoctorBacklogInfo(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq) {
        return Result.success(backlogService.pageQueryDoctorBacklogInfo(queryDoctorBacklogReq));
    }

    /**
     * 医生待办列表V2(分页)——老接口不能试用大部分场景，该接口可以
     */
    @PostMapping("/doctor/backlog/page/v2")
    @ApiOperation(value = "医生待办列表V2")
    public Result<PageResult<BacklogVO>> pageQueryDoctorBacklogInfoV2(@RequestBody QueryDoctorBacklogReq queryDoctorBacklogReq) {
        return Result.success(backlogService.pageQueryDoctorBacklogInfoV2(queryDoctorBacklogReq));
    }

    @GetMapping("/getNextBackLogInfo")
    @ApiOperation(value = "获取下一个待办")
    public Result<BacklogVO> getNextBackLogInfo(@RequestParam("bussinessType") Integer bussinessType, @RequestParam("previousBussinessId") Long previousBussinessId) {
        return Result.success(backlogService.getNextBackLogInfo(bussinessType, previousBussinessId));
    }
}
