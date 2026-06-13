package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.core.util.ObjectUtil;
import cn.strong.letao.msg.center.remote.api.common.constant.ChannelTypeEnum;
import cn.strong.letao.msg.center.remote.api.common.constant.ContentFormatEnum;
import cn.strong.letao.msg.center.remote.api.model.producer.ProducerSendBatchDirectRequest;
import com.naiterui.ehp.bs.recommend.remote.plus.LeTaoRemoteApiPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author huangpeng
 * @description LeTaoReportMsgHandler
 * @since 2024/5/10
 */
@Slf4j
@Service
public class LeTaoReportMsgHandler {

    @Value("${letao.shiqiang.appId:letao_202405061908104194}")
    private String shiQiangAppId;

    @Resource
    private LeTaoRemoteApiPlus leTaoRemoteApiPlus;

    public static final Long ORG_ROOT_ID = 1L;

    private static final String PRESCRIPTION_UP_TITLE = "协定方上架通知";

    private static final String PRESCRIPTION_UP_CONTENT = "%s已上架。";

    private static final String PRESCRIPTION_UP_CONTENT_LEADER = "您所管辖区域截止目前新上架的协定方:<br/>" +
            "%s";

    private static final String MSG_BIZ_CODE = "agreement_tool";

    public void sendPrescriptionUpMsg(Integer type, String prescriptionName, Long receiverUserId) {
        if (ObjectUtil.isNull(receiverUserId)) {
            log.warn("消息接收人id不能为空");
            return;
        }
        try {
            ProducerSendBatchDirectRequest request = new ProducerSendBatchDirectRequest();
            request.setTitle(PRESCRIPTION_UP_TITLE);
            request.setContentFormat(ContentFormatEnum.RICH_TEXT.getCode());
            if (type == 1) {
                request.setContent(String.format(PRESCRIPTION_UP_CONTENT, prescriptionName));
            } else {
                request.setContent(String.format(PRESCRIPTION_UP_CONTENT_LEADER, prescriptionName));
            }
            request.setOrgRootId(ORG_ROOT_ID);
            // 生产者唯一标识: 乐桃集成平台应用 appId
            request.setProducerCode(shiQiangAppId);
            //调用方自己定义方便检索的,类似消息分类
            request.setMsgBizCode(MSG_BIZ_CODE);
            request.setChannelTypes(Collections.singleton(ChannelTypeEnum.INTERNAL_MESSAGE.getCode()));
            request.setReceiverUserIds(Collections.singleton(receiverUserId));
            request.setOperatorId(0L);
            leTaoRemoteApiPlus.sendReportFormsMsg(request);
        } catch (Exception e) {
            log.error("乐桃消息推送异常", e);
        }
    }
}
