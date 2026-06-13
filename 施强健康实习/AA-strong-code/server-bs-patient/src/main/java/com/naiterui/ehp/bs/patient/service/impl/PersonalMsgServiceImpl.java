package com.naiterui.ehp.bs.patient.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bp.utils.notice.AppNoticeUtil;
import com.naiterui.ehp.bs.patient.service.IPersonalMsgService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.ImgUtil;

@Service
public class PersonalMsgServiceImpl implements IPersonalMsgService {

    // 优惠券
    public static final int MSG_TYPE_COUPON = 1;
    // 免费道具
    public static final int MSG_TYPE_REWARD_PROP = 2;
    // 视频订单
    public static final int MSG_TYPE_ORDER = 3;
    // b2c商品订单
    public static final int MSG_TYPE_PRO_ORDER = 4;
    // 优惠券文案
    public static final String PERSONAL_MSG_COUPON = ConfigKeyUtil.getString("notice.context.coupon");
    // 免费道具文案
    public static final String PERSONAL_MSG_REWARD_PROP = ConfigKeyUtil.getString("notice.context.reward_prop");

    private static final Logger LOGGER = LoggerFactory.getLogger(PersonalMsgServiceImpl.class);

    @Override
    public void savePtSendMessage(Long patientId, Integer type, String message, String linkValue) throws BusinessException {
        // 当用户未患者端时,需要将发送的push保存到私人记录中
        String img = ImgUtil.getNoticeImgDomain(type);
        String linkUrl;
        try {
            switch (type) {
                case MSG_TYPE_COUPON:
                    linkUrl = AppJumpProtocol.PT_COUPON.parse();
                    break;
                case MSG_TYPE_REWARD_PROP:
                    linkUrl = "";
                    break;
                case MSG_TYPE_ORDER:
                    linkUrl = AppJumpProtocol.PT_VIDEO_ORDER_DETAIL.parse(linkValue);
                    break;
                default:
                    linkUrl = "";
                    break;
            }
            AppNoticeUtil.PtDynamicInfo info = new AppNoticeUtil.PtDynamicInfo(message, System.currentTimeMillis(), linkUrl, img);
            AppNoticeUtil.sendSingleNotice(ConfigKeyUtil.getString("amp.host.url"), patientId, AppNoticeUtil.NoticeType.PT_DYNAMIC_INFO, info);
        } catch (Exception e) {
            LOGGER.error("发生异常", e);
        }
        // patientPersonalMsgDao.save(new PatientPersonalMsg(patientId, type, message, linkValue));
        String userType = "p";
        // 1.将个人消息发送push
        try {
            sendPushMsg(patientId, message, userType, AppJumpProtocol.PT_MYMESSAGE.parse());
        } catch (JsonProcessingException e) {
            LOGGER.error("转换json异常", e);
        }
    }

    @Override
    public void saveDrSendMessage(Long doctorId, Integer type, String message, String linkValue) throws BusinessException {
        String userType = "d";
        // 1.将个人消息发送push
        try {
            sendPushMsg(doctorId, message, userType, AppJumpProtocol.DR_VIDEO_ORDER_LIST.parse());
        } catch (JsonProcessingException e) {
            LOGGER.error("转换json异常", e);
        }
    }

    @Override
    public void sendPushMsg(Long patientId, String message, String userType, String linkUrl) {
        // 调用远程接口发送push
        String sendUrl = ConfigKeyUtil.getString("push.message.server");
        if (linkUrl == null || linkUrl.length() == 0) {
            try {
                linkUrl = AppJumpProtocol.PT_HOME.parse(linkUrl);
            } catch (JsonProcessingException e) {
                LOGGER.info("转换json异常", e);
            }
        }
        Map<String, String> params = new HashMap<>();
        params.put("userId", String.valueOf(patientId));
        params.put("pushMessage", message);
        params.put("userType", userType);
        params.put("linkUrl", linkUrl);
        LOGGER.info("远程接口请求url: " + sendUrl + ",请求参数为:" + params);
        //String result = HttpRequestUtils.doPost(sendUrl, params);
        String result = RpcHttpUtils.syncCallPost(sendUrl, params).getData();
        if (result != null) {
            LOGGER.info("远程接口返回result：" + result);
        }
    }

    @Override
    public void sendImNotice(Long doctorId, Long patientId, Long reservationId, Integer reservationStatus) {
        AppNoticeUtil.ReservationMind mind = new AppNoticeUtil.ReservationMind(patientId, reservationId, reservationStatus);
        try {
            AppNoticeUtil.sendSingleNotice(ConfigKeyUtil.getString("amp.host.url"), doctorId, AppNoticeUtil.NoticeType.DR_RESERVATION_MIND, mind);
        } catch (Exception e) {
            LOGGER.error("发送通知类消息错误信息", e);
        }
    }
}
