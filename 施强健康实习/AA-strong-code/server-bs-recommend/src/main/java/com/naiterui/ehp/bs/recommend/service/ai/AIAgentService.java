package com.naiterui.ehp.bs.recommend.service.ai;

import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.mq.AiSaveAgentServiceMqMsg;
import com.drstrong.health.common.mq.ImMsgInfoMqMsg;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.naiterui.ehp.bs.recommend.dto.ai.AiAgentTestCardDTO;

public interface AIAgentService {

    /**
     * 发送处方待购智能体消息
     */
    void sendPrescriptionWaitBuyAiAgentMsg(ImMsgInfoMqMsg imMsgInfoMqMsg);

    /**
     * 处方待购智能体服务开始
     *
     * @param agentServiceMqMsg
     */
    void startPreWaitBuyAiAgentService(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg);


    /**
     * 处方待购智能体服务结束
     *
     * @param agentServiceMqMsg
     */
    void stopPreWaitBuyAiAgentService(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg);


    /**
     * 测试推送待购短信
     * @param agentServiceMqMsg
     */
    void startPreWaitBuyAiAgentTestSendSms(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg);

    void startPreWaitBuyAiAgentTestSendAiMsg(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg);

    void sendAiAgentCommonService(PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg, AiSceneRequest request);

    /**
     * 获取ai卡片消息
     */
    void sendAiCardTest(AiAgentTestCardDTO aiAgentTestCardDTO);

    /**
     * 保存场景、发放主动任务
     */
    void saveAiAgentAndMsgSendCommonService(PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg);

    /**
     * 智能体保存服务
     */
    void startAiAgentSaveService(AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg);

    /**
     * ai外部调用发放主动服务
     */
    void aiPostAgentService(PreWaitBuyAiAgentServiceMqMsg agentServiceMqMsg);
}
