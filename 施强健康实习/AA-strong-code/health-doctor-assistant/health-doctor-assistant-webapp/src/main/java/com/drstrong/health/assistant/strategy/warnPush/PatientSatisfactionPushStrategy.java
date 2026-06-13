package com.drstrong.health.assistant.strategy.warnPush;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.entity.AiComplaintPushEntity;
import com.drstrong.health.assistant.entity.DaEvaluationWorkOrder;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.service.AiComplaintPushService;
import com.drstrong.health.assistant.service.DaEvaluationWorkOrderService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *
 * @Description 患者满意情况推送
 * @Author wxy
 * @Date 2025/12/19 11:42
 **/
@Slf4j
@Component
public class PatientSatisfactionPushStrategy implements HealthManagePushStrategy {

    @Resource
    private SystemAlarmApi systemAlarmApi;

    @Resource
    private DaEvaluationWorkOrderService daEvaluationWorkOrderService;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private AiComplaintPushService aiComplaintPushService;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Override
    public void pushHealthManageWarn() {
        //TODO 如果要求性能后期可以优化异步多线程处理
//        try {
            log.info("开始执行患者满意情况推送策略");
            // 设置统计时间范围：当天0：00~24:00
       //LocalDateTime startTime = LocalDateTime.now().minusMonths(1);
            LocalDateTime startTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endTime = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

            // 查询患者满意度情况
            // 获取今日不满意评价数量
            int unsatisfiedCount = daEvaluationWorkOrderService.getUnsatisfiedCount(
                    startTime,
                    endTime
            );

            // 获取今日满意评价数量
            int satisfiedCount = daEvaluationWorkOrderService.getSatisfiedCount(
                    startTime,
                    endTime
            );

            // 计算总评价数
            int totalCount = unsatisfiedCount + satisfiedCount;

            // 构造消息内容
        // 构造消息内容
        StringBuilder messageBody = new StringBuilder();
        messageBody.append(DateUtil.format(LocalDateTime.now(), "yyyy年MM月dd日"))
                .append("健管数据").append("\n\n")
                .append("患者满意情况\n\n")
                .append("1、收集满意数共计").append(totalCount)
                .append("个（好评").append(satisfiedCount)
                .append("个+差评").append(unsatisfiedCount).append("个）\n\n");

        //构造好评信息体
        String goodReviewText = buildGoodReviewText(startTime, endTime);
        if (goodReviewText != null && !goodReviewText.isEmpty()) {
            messageBody.append("1.1、好评：\n").append(goodReviewText).append("\n");
        }

        //构造差评信息体
        String badReviewText = buildBadReviewText(startTime, endTime);
        if (badReviewText != null && !badReviewText.isEmpty()) {
            messageBody.append("1.2、差评：\n").append(badReviewText).append("\n");
        }

        //构造患者投诉风险共计信息体
        String complaintRiskText = buildComplaintRiskText(startTime, endTime);
        int complaintRiskCount = getComplaintRiskCount(startTime, endTime);
        if (complaintRiskText != null && !complaintRiskText.isEmpty()) {
            messageBody.append("2、患者投诉风险共计").append(complaintRiskCount)
                    .append("个\n").append(complaintRiskText).append("\n");
        }

        log.info("构建完成推送消息内容: {}", messageBody);
            ConstructionAlarmRequest constructionAlarmRequest = new ConstructionAlarmRequest();
            constructionAlarmRequest.setMessageBody(messageBody.toString());
            // 远程调用发送告警
            systemAlarmApi.sendPushSystemAlarm(constructionAlarmRequest);
            log.info("患者满意情况推送成功");
//        } catch (Exception e) {
//            log.error("患者满意情况推送失败", e);
//        }
    }

    /**
     * 构造好评信息体
     */
    private String buildGoodReviewText(LocalDateTime startTime, LocalDateTime endTime) {
        // 使用新的查询方法，使用 created_at 字段，与总数查询保持一致
        List<SatisfactionEvaluationResp> goodReviews = daEvaluationWorkOrderService.listByCreatedAt(
                startTime,
                endTime,
                Arrays.asList(4, 5)  // 好评：4,5
        );
        
        if (CollUtil.isEmpty(goodReviews)) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (SatisfactionEvaluationResp review : goodReviews) {
            String line = buildReviewLine(review);
            if (line != null && !line.isEmpty()) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * 构造单条评价信息行
     * 格式：健管XXX（患者XXX+id+手机号/医生XXX/BDXXX），工单IDXXX
     */
    private String buildReviewLine(SatisfactionEvaluationResp review) {
        try {
            Long ucPatientId = null;
            String patientName = "-";
            String patientPhone = "-";
            Long ucDoctorId = null;
            String doctorName = "-";
            String bdName = "-";

            // 先查询工单信息，从extraInfo中获取患者ID和医生ID
            if (review.getWorkOrderId() != null) {
                try {
                    // 通过WorkOrderCenterFeignPlus查询工单信息，从extraInfo中获取ucDoctorId和ucPatientId
                    WorkOrderInfoRespDto workOrder = workOrderCenterFeignPlus.queryWorkOrderById(review.getWorkOrderId());
                    if (workOrder != null && workOrder.getExtraInfo() != null) {
                        HealthExtraInfo extraInfo = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
                        if (extraInfo != null) {
                            // 从工单extraInfo中获取患者ID
                            ucPatientId = extraInfo.getUcPatientId();
                            // 从工单extraInfo中获取医生ID
                            ucDoctorId = extraInfo.getUcDoctorId();
                        }
                    }
                } catch (Exception e) {
                    log.warn("获取工单信息失败，workOrderId:{}", review.getWorkOrderId(), e);
                }
            }

            // 获取患者信息
            if (ucPatientId != null) {
                try {
                    PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
                    // 修复：当 patientVO 不为 null 但 getName() 返回 null 时，使用 nickName 或 "-"
                    if (patientVO != null) {
                        patientName = patientVO.getName() != null ? patientVO.getName() 
                                : (patientVO.getNickName() != null ? patientVO.getNickName() : "-");
                        patientPhone = patientVO.getPhone() != null ? patientVO.getPhone() : "-";
                    }
                } catch (Exception e) {
                    log.warn("获取患者信息失败，ucPatientId:{}", ucPatientId, e);
                }
            }

            // 获取医生信息和BD信息
            if (ucDoctorId != null) {
                try {
                    // 获取医生信息
                    DoctorVO doctorVO = doctorFeignPlus.selectByUcDoctorId(ucDoctorId);
                    doctorName = doctorVO != null ? doctorVO.getName() : "-";
                    // 获取BD信息
                    BsUserInfoVO bdVO = ucUserFacade.selectBDByDoctorId(ucDoctorId).getData();
                    bdName = bdVO != null ? bdVO.getUserName() : "-";
                } catch (Exception e) {
                    log.warn("获取医生或BD信息失败，ucDoctorId:{}", ucDoctorId, e);
                }
            }

            // 健管名称
            String assistantName = review.getAssistantName() != null ? review.getAssistantName() : "-";

            // 格式：健管XXX（患者XXX+id+手机号/医生XXX/BDXXX），工单IDXXX
            return String.format("健管%s（患者%s+%d+%s/医生%s/BD%s），工单ID%d",
                    assistantName, patientName, ucPatientId != null ? ucPatientId : 0L, patientPhone, doctorName, bdName, review.getWorkOrderId());
        } catch (Exception e) {
            log.error("构造评价信息行失败，review:{}", review, e);
            return "";
        }
    }

    /**
     * 构造差评信息体
     */
    private String buildBadReviewText(LocalDateTime startTime, LocalDateTime endTime) {
        // 使用新的查询方法，使用 created_at 字段，与总数查询保持一致
        List<SatisfactionEvaluationResp> badReviews = daEvaluationWorkOrderService.listByCreatedAt(
                startTime,
                endTime,
                Arrays.asList(1, 2)  // 差评：1,2
        );
        
        if (CollUtil.isEmpty(badReviews)) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (SatisfactionEvaluationResp review : badReviews) {
            String line = buildReviewLine(review);
            if (line != null && !line.isEmpty()) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * 构造患者投诉风险共计信息体
     */
    private String buildComplaintRiskText(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            // 查询指定时间范围内的投诉风险工单
            List<AiComplaintPushEntity> complaintList = aiComplaintPushService.lambdaQuery()
                    .ge(AiComplaintPushEntity::getCreatedAt, startTime)
                    .le(AiComplaintPushEntity::getCreatedAt, endTime)
                    .eq(AiComplaintPushEntity::getDelFlag, 0)
                    .list();

            if (CollUtil.isEmpty(complaintList)) {
                return "";
            }

            StringBuilder sb = new StringBuilder();
            for (AiComplaintPushEntity complaint : complaintList) {
                try {
                    // 获取患者信息
                    PatientVO patientVO = patientFeignPlus.selectByUcUserId(complaint.getPatientUserId());
                    // 修复：当 patientVO 不为 null 但 getName() 返回 null 时，使用 nickName 或 "-"
                    String patientName = "-";
                    String patientPhone = "-";
                    if (patientVO != null) {
                        patientName = patientVO.getName() != null ? patientVO.getName() 
                                : (patientVO.getNickName() != null ? patientVO.getNickName() : "-");
                        patientPhone = patientVO.getPhone() != null ? patientVO.getPhone() : "-";
                    }
                    Long ucPatientId = complaint.getPatientUserId();

                    // 获取医生信息
                    DoctorVO doctorVO = doctorFeignPlus.selectByUcDoctorId(complaint.getDoctorUserId());
                    String doctorName = doctorVO != null ? doctorVO.getName() : "-";

                    // 获取BD信息
                    BsUserInfoVO bdVO = ucUserFacade.selectBDByDoctorId(complaint.getDoctorUserId()).getData();
                    String bdName = bdVO != null ? bdVO.getUserName() : "-";

                    // 从本地数据库获取工单信息以获取分配的健管
                    String assistantName = "暂无人工处理";
                    if (complaint.getWorkOrderId() != null) {
                        try {
                            WorkOrderInfoRespDto workOrder = workOrderCenterFeignPlus.queryWorkOrderById(complaint.getWorkOrderId());
                            if (workOrder != null && workOrder.getExtraInfo() != null) {
                                HealthExtraInfo extraInfo = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
                                if (extraInfo != null) {
                                    // 优先使用acceptorName（受理者姓名）
                                    if (extraInfo.getAcceptorName() != null && !extraInfo.getAcceptorName().isEmpty()) {
                                        assistantName = "健管" + extraInfo.getAcceptorName();
                                    } else if (extraInfo.getErpSn() != null && !extraInfo.getErpSn().isEmpty()) {
                                        // 如果没有acceptorName，通过erpSn查询健管信息
                                        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFeignPlus.selectByErpId(extraInfo.getErpSn());
                                        if (daDoctorAssistantVO != null) {
                                            assistantName = "健管" + daDoctorAssistantVO.getRealName();
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            log.warn("获取工单信息失败，workOrderId:{}", complaint.getWorkOrderId(), e);
                        }
                    }

                    // 格式：患者XXX+id+手机号/医生XXX/BDXXX：（ID:****）分配：健管XXX
                    String line = String.format("患者%s+%d+%s/医生%s/BD%s：（ID:%d）分配：%s",
                            patientName, ucPatientId, patientPhone, doctorName, bdName,
                            complaint.getWorkOrderId() != null ? complaint.getWorkOrderId() : 0, assistantName);
                    sb.append(line).append("\n");
                } catch (Exception e) {
                    log.error("构造投诉风险信息行失败，complaint:{}", complaint, e);
                }
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("构造患者投诉风险信息体失败", e);
            return "";
        }
    }

    /**
     * 获取投诉风险数量
     */
    private int getComplaintRiskCount(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            return (int) aiComplaintPushService.lambdaQuery()
                    .ge(AiComplaintPushEntity::getCreatedAt, startTime)
                    .le(AiComplaintPushEntity::getCreatedAt, endTime)
                    .eq(AiComplaintPushEntity::getDelFlag, 0)
                    .count();
        } catch (Exception e) {
            log.error("获取投诉风险数量失败", e);
            return 0;
        }
    }

    @Override
    public String getStrategyName() {
        return "患者满意情况";
    }

    @Override
    public int order() {
        return 4;
    }
}
