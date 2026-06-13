package com.drstrong.health.assistant.remote.api.patientWorkOrder;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author xuchenkang
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/patient/work/order")
public interface PatientWorkOrderRemoteApi {

    /**
     * 查询是否满足健管工单创建
     *
     * 1.是否是第二次创建
     * 2.该患者是否有待分配、待处理、处理中的工单
     * 3.上个私聊工单是否有工单痕迹
     */
    @GetMapping("/checkIfCreatePrivateChatRightNow")
    CommonResponse<Boolean> checkIfCreatePrivateChatRightNow(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    /**
     * 判定是否关联发放健管
     *
     * 1.查询上一个完成私聊工单的健管是否坐班
     * 2.如果不坐班随机分配
     * 3.如果坐班则关联da_doctor_patient_relation数据
     */
    @PostMapping("/patientCheckAndAddRelation")
    CommonResponse<Void> patientCheckAndAddRelation(@RequestBody PatientAddRelationDTO patientAddRelationDTO);


    /**
     * 处方待购转人工
     *
     * @param request
     * @return
     */
    @PostMapping("/toArtificial/preWaitBuy")
    CommonResponse<Void> toArtificial(@RequestBody AiSceneRequest request);
}
