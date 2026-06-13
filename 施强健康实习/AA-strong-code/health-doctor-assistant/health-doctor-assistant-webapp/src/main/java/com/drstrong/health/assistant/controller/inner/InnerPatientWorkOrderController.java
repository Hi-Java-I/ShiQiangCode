package com.drstrong.health.assistant.controller.inner;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.assistant.feign.pro.AIAssistantFeignPlus;
import com.drstrong.health.assistant.service.IAiAgentBusinessService;
import com.drstrong.health.assistant.service.IPatientWorkOrderService;
import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.response.doctorassistant.AssistantPatientIfCreateResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @ClassName InnerPatientWorkOrderController
 * @Description
 * @Author xuchenkang
 * @Date 2024/9/3 15:17
 */
@RestController
@RequestMapping("/inner/doctor-assistant")
@Slf4j
public class InnerPatientWorkOrderController {

    @Autowired
    private IPatientWorkOrderService patientWorkOrderService;

    @Resource
    private IAiAgentBusinessService aiAgentService;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    /**
     * 查询是否满足健管工单创建
     * <p>
     * 1.是否是第二次创建
     * 2.该患者是否有待分配、待处理、处理中的工单
     * 3.上个私聊工单是否有工单痕迹
     */
    @GetMapping("/patient/work/order/checkIfCreatePrivateChatRightNow")
    public CommonResponse<AssistantPatientIfCreateResponse> checkIfCreatePrivateChatRightNow(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) {
        log.info("患者私聊工单-查询是否满足健管工单创建ucPatientId：{} ucDoctorId:{}", ucPatientId, ucDoctorId);
        return CommonResponse.success(patientWorkOrderService.checkIfCreatePrivateChatRightNow(ucPatientId, ucDoctorId));
    }

    /**
     * 判定是否关联发放健管
     * <p>
     * 1.查询上一个完成私聊工单的健管是否坐班
     * 2.如果不坐班随机分配
     * 3.如果坐班则关联da_doctor_patient_relation数据
     */
    @PostMapping("/patient/work/order/patientCheckAndAddRelation")
    public CommonResponse<Void> patientCheckAndAddRelation(@RequestBody PatientAddRelationDTO patientAddRelationDTO) {
        log.info("患者私聊工单-判定是否关联发放健管入参patientAddRelationDTO：{}", patientAddRelationDTO);
        patientWorkOrderService.patientCheckAndAddRelation(patientAddRelationDTO);
        return CommonResponse.success();
    }

    /**
     * 转人工-处方待购工单
     *
     * @param request
     * @return
     */
    @PostMapping("/patient/work/order/toArtificial/preWaitBuy")
    public CommonResponse<Void> toArtificialPreWaitBuy(@RequestBody AiSceneRequest request) {
        log.info("患者转人工-处方待购工单request：{}", JSONUtil.toJsonStr(request));
        aiAgentService.toArtificial(request);
        return CommonResponse.success();
    }

    @GetMapping("/chat/call")
    public CommonResponse<String> chat(@RequestParam(value = "chatId") String chatId,
                                       @RequestParam(value = "patientUcUserId") Long patientUcUserId,
                                       @RequestParam(value = "doctorUcUserId") Long doctorUcUserId,
                                       @RequestParam(value = "userContent") String userContent,
                                       @RequestParam(value = "bizType") String bizType) {
        return CommonResponse.success(aiAssistantFeignPlus.call(chatId, patientUcUserId, doctorUcUserId, userContent, bizType));
    }
}
