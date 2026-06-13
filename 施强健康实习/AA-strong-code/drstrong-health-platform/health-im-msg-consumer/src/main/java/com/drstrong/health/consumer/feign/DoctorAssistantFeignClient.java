package com.drstrong.health.consumer.feign;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.response.doctorassistant.AssistantPatientIfCreateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author liping
 * @since 2022/10/12
 */
@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
@Component
public interface DoctorAssistantFeignClient {

    /**
     *  回调随访疗效跟踪工单
     *
     * @param message 信息
     * @return
     */
    @Async
    @PostMapping("/inner/mq/doctorAssistant/createWorkOrder/efficacyTrackingWorkOrder")
    CommonResponse createEfficacyTrackingWorkOrder(Object message);


    /**
     * 查询是否满足健管工单创建
     * <p>
     * 1.是否是第二次创建
     * 2.该患者是否有待分配、待处理、处理中的工单
     * 3.上个私聊工单是否有工单痕迹
     */
    @GetMapping("/inner/doctor-assistant/patient/work/order/checkIfCreatePrivateChatRightNow")
    CommonResponse<AssistantPatientIfCreateResponse> checkIfCreatePrivateChatRightNow(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    /**
     * 判定是否关联发放健管
     * <p>
     * 1.查询上一个完成私聊工单的健管是否坐班
     * 2.如果不坐班随机分配
     * 3.如果坐班则关联da_doctor_patient_relation数据
     */
    @PostMapping("/inner/doctor-assistant/patient/work/order/patientCheckAndAddRelation")
    CommonResponse<Void> patientCheckAndAddRelation(@RequestBody PatientAddRelationDTO patientAddRelationDTO);

    /**
     * AI聊天接口
     *
     * @param chatId
     * @param patientUcUserId
     * @param doctorUcUserId
     * @param userContent
     * @param bizType
     * @return
     */
    @GetMapping("/inner/doctor-assistant/chat/call")
    CommonResponse<String> chat(@RequestParam(value = "chatId") String chatId,
                                @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                                @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                                @RequestParam(value = "userContent") String userContent,
                                @RequestParam(value = "bizType") String bizType);

}
