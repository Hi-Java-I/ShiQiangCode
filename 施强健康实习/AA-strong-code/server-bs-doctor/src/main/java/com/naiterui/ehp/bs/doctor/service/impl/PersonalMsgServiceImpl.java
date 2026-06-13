package com.naiterui.ehp.bs.doctor.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.notice.AppNoticeUtil;
import com.naiterui.ehp.bp.utils.notice.AppNoticeUtil.NoticeType;
import com.naiterui.ehp.bs.doctor.service.IPersonalMsgService;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.utils.PushUtil;
import com.naiterui.ehp.bs.doctor.utils.UserType;
import org.springframework.stereotype.Service;

@Service
public class PersonalMsgServiceImpl implements IPersonalMsgService {

    public static final int MSG_TYPE_COUPON = 1;
    public static final int MSG_TYPE_REWARD_PROP = 2;
    public static final int MSG_TYPE_ORDER = 3;
    public static final int MSG_TYPE_PRO_ORDER = 4;

    @Override
    public void savePtMessage(Long patientId, Integer type, String message, String linkValue) {
        // 当用户未患者端时,需要将发送的push保存到私人记录中
        String img = ImageUrlUtil.getNoticeImgDomain(type);
        String linkUrl = "";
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
            AppNoticeUtil.sendSingleNotice(ConfigUtil.getString("amp.host.url"), patientId, NoticeType.PT_DYNAMIC_INFO, info);
        } catch (Exception ignored) {
            
        }
    }

    @Override
    public void savePtSendMessage(Long patientId, Integer type, String message, String linkValue) {
        savePtMessage(patientId, type, message, linkValue);
        try {
            PushUtil.pushMessage(patientId, message, AppJumpProtocol.PT_MYMESSAGE.parse(), UserType.PATIENT);
        } catch (JsonProcessingException ignored) {
            
        }
    }

    @Override
    public void sendVideoPushMessage(Long doctorId, String message) {
        try {
            PushUtil.pushMessage(doctorId, message, AppJumpProtocol.DR_VIDEO_ORDER_LIST.parse(), UserType.DOCTOR);
        } catch (JsonProcessingException ignored) {
            
        }
    }

}
