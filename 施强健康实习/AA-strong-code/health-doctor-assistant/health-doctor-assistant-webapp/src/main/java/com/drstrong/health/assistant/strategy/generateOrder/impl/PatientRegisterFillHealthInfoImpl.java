package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component("PatientRegisterFillHealthInfoGenerateOrder")
public class PatientRegisterFillHealthInfoImpl extends GenerateOrderParent implements IGenerateOrderStrategy {

    public static final String DA_SAY_HELLO_MSG = "您好，欢迎来到%s医生的工作室，我是%s医生的助手，为了方便医生更好地了解您的病情，后续我们也能对您的病情给予更好的管理和服务，请您填写一下您的健康档案信息哦~感谢您的配合~";

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private DoctorFacade doctorFacade;

    @Override
    public Result<Void> generateOrder(GenerateOrderRequest request) {
        Result<Void> result = super.commonGenerateOrder(request);
        if (result.isSuccess()) {
            Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(request.getUcDoctorId());
            String doctorName = Optional.ofNullable(doctorVOResult).map(Result::getData).map(DoctorVO::getName).orElse("");

            // 给患者所在医助群发送打招呼消息和健康档案填写消息
            String assistantPatientGroupId = request.getAssistantPatientGroupId();
            Long patientId = request.getPatientId();
            Long ucPatientId = request.getUcPatientId();
            sendMsgToPatientPrivateGroup(patientId, ucPatientId, doctorName, assistantPatientGroupId);
        }
        return result;
    }
    private void sendMsgToPatientPrivateGroup(Long patientId, Long ucPatientId, String doctorName, String groupId) {
        // 以”医助“身份给患者发送打招呼消息
        String content = String.format(DA_SAY_HELLO_MSG, doctorName, doctorName);
        CommonResponse<MsgVO> textMsg = imServiceApi.sendTextMessageToGroupWithGroupIdByDoctorAssistant(groupId, content);
        log.info("创建患者注册填写健康档案工单，发送文本消息结果：{}", textMsg);

        // 以”医助“身份给患者发送健康档案填写消息
        Map<String, Object> msgContentMap = new HashMap<>();
        msgContentMap.put("ucPatientId", ucPatientId);
        msgContentMap.put("patientId", patientId);
        CommonResponse<MsgVO> healthInfo = imServiceApi.sendCustomMessageToGroupByDoctorAssistant(groupId, String.valueOf(MsgTypeEnum.FILL_HEALTH_INFO.getBusinessType()), msgContentMap);
        log.info("创建患者注册填写健康档案工单，发送填写健康档案消息结果：{}", healthInfo);
    }
}
