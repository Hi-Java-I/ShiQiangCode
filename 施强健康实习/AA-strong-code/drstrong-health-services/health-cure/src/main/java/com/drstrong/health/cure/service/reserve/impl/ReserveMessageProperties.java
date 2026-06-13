package com.drstrong.health.cure.service.reserve.impl;

import cn.hutool.core.date.DateUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/23 17:19
 */
@Component
@Data
public class ReserveMessageProperties {

    @Value("${reserve.cancel.msg:%s已取消复诊预约。}")
    private String cancelReserveMsg;

    @Value("${reserve.confirm.msg:%s已确认复诊预约，请按时线下就诊。}")
    private String confirmReserveMsg;

    @Value("${reserve.offline.treatment.msg:线下就诊时请扫码医生二维码确认。}")
    private String offlineTreatmentMsg;

    @Value("${reserve.help.msg:医生助手已帮您预约，请按时线下就诊。}")
    private String helpMsg;

    @Value("${reserve.modify.msg:医生修改了预约就诊时间，请尽快进入确认}")
    private String modifyMsg;

    @Value("${reserve.order.detail.page:/pages/hospital/registerDetail?reserveId=%s&fromWechat=1}")
    private String reserveOrderDetailPage;

    @Value("${reserve.third.group.page:/pages/home/groupChatRoom/groupChatRoom?myChatName=%s&chatTitle=%s&groupId=%s&fromWechat=1}")
    private String thirdGroupPage;

    @Value("${reserve.notice.doctor.msg:医生您好，明日（%s）您有%s位患者线下就诊，<font color='#3F64FF'><a href='{\"K\":\"scheduleMind\",\"V\":\"%s\"}'>可在日程中查看详情。</a></font>}")
    private String doctorNoticeMsg;

    @Value("${reserve.wx.msg.platform:2}")
    private Integer platformId = 2;

    @Value("${reserve.wx.msg.reserve.notice.templateId:25}")
    private Integer reserveNoticeMsgTemplateId = 25;

    @Value("${reserve.wx.msg.reserve.cancel.templateId:29}")
    private Integer reserveCancelMsgTemplateId = 29;

    @Value("${reserve.wx.msg.reserve.result.templateId:30}")
    private Integer reserveResultMsgTemplateId = 30;

    @Value("${reserve.wx.msg.reserve.success.templateId:31}")
    private Integer reserveSuccessMsgTemplateId = 31;

    @Value("${reserve.notice.page:/pages/hospital/registerDetail?reserveId=%s&fromWechat=1}")
    private String reserveNoticePage;


    @Value("${reserve.notice.offline.msg:明日线下复诊时请扫医生二维码确认复诊}")
    private String reserveOfflineNoticeMsg;

    @Value("${reserve.notice.online.msg:明日为复诊日请按时发起线上复诊}")
    private String reserveOnlineNoticeMsg;


    public String buildDoctorNoticeMsg(Date date, Integer number) {
        return String.format(doctorNoticeMsg, DateUtil.format(date, "M月dd日"), number, DateUtil.format(date, "yyyy-MM-dd"));
    }
}
