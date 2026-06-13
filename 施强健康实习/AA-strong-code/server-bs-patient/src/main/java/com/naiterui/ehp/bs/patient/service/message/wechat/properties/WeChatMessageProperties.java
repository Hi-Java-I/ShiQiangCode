package com.naiterui.ehp.bs.patient.service.message.wechat.properties;

import com.drstrong.health.common.enums.AgencyIdEnum;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 11:21
 */
@Data
@Component
public class WeChatMessageProperties implements Serializable {

    @Value("${wechat.message.custom.url:https://api.weixin.qq.com/cgi-bin/message/custom/send?access_token=}")
    private String customMessageUrl;

    @Value("${wechat.message.thumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
    private String thumbMediaId;

    @Value("${wechat.message.firstSubscribeMsg:欢迎关注施强健康公众号,点击下方链接咨询健管师吧~}")
    private String firstSubscribeMsg;

//    @Value("${wechat.message.firstSubscribeThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
//    private String firstSubscribeThumbMediaId;

    @Value("${wechat.message.tongluFirstSubscribeThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
    private String tongluFirstSubscribeThumbMediaId;

    @Value("${wechat.message.hnFirstSubscribeThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
    private String hnFirstSubscribeThumbMediaId;

    public String getFirstSubscribeThumbMediaId(Integer agencyId) {
        return AgencyIdEnum.TONG_LU.getCode().equals(agencyId) ? tongluFirstSubscribeThumbMediaId : hnFirstSubscribeThumbMediaId;
    }

    @Value("${wechat.message.doctorPageMsg:欢迎来到%s医生云工作室，点击下方链接咨询医生吧~}")
    private String doctorPageMsg;

//    @Value("${wechat.message.doctorPageThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
//    private String doctorPageThumbMediaId;

    @Value("${wechat.message.tongluDoctorPageThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
    private String tongluDoctorPageThumbMediaId;

    @Value("${wechat.message.hnDoctorPageThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
    private String hnDoctorPageThumbMediaId;

    public String getDoctorPageThumbMediaId(Integer agencyId) {
        return AgencyIdEnum.TONG_LU.getCode().equals(agencyId) ? tongluDoctorPageThumbMediaId : hnDoctorPageThumbMediaId;
    }

    @Value("${wechat.message.improveInformationMsg:欢迎来到%s医生云工作室，请尽快完善个人信息。}")
    private String improveInformationMsg;

//    @Value("${wechat.message.improveInformationThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
//    private String improveInformationThumbMediaId;

    @Value("${wechat.message.tongluImproveInformationThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
    private String tongluImproveInformationThumbMediaId;

    @Value("${wechat.message.hnImproveInformationThumbMediaId:Mdp-tVBZwCSeSMfiGKiI_qw9vGZfyp8kF8ez0NEXP5qXFNrBof5IlAPeeRyojPhF}")
    private String hnImproveInformationThumbMediaId;

    public String getImproveInformationThumbMediaId(Integer agencyId) {
        return AgencyIdEnum.TONG_LU.getCode().equals(agencyId) ? tongluImproveInformationThumbMediaId : hnImproveInformationThumbMediaId;
    }

    @Value("${wechat.message.improveInformationTextMsg:请尽快完善个人信息，为了让您随时找到医生。}")
    private String improveInformationTextMsg;

    @Value("${wechat.message.uploadOfflineEmrMsg:若您已完成门诊就诊，请上传您的门诊病历、处方及检查单，我们将为您提供全病程服务。}")
    private String uploadOfflineEmrTextMsg;

    @Value("${wechat.message.sendPatientCureEmrMsg:请点击卡片进入小程序确定您的下次复诊时间}")
    private String sendPatientCureTextMsg;

    @Value("${wechat.message.reserveTextMsg:您有一张【%s医生】的预约单还未就诊。}")
    private String reserveTextMsg;

    @Value("${wechat.message.improveInformationLinkMsg:点击完善个人信息>}")
    private String improveInformationLinkMsg;

    @Value("${wechat.message.uploadOfflineEmrLinkMsg:补充诊疗记录>}")
    private String uploadOfflineEmrLinkMsg;

    @Value("${wechat.message.reserveLinkMsg:请点此确认是否已就诊>}")
    private String reserveLinkMsg;

    @Value("${wechat.message.doctorAdviceUploadOfflineEmrTextMsg:若您已完成线下就诊，请尽快上传您的病历资料}")
    private String doctorAdviceUploadOfflineEmrTextMsg;

    // @Value("${wechat.message.reminderTemplateTextMsg:您的复诊时间快到了，可进入小程序向医助确认复诊时间或拨打电话0571-87030008。}")
    @Value("${wechat.message.reminderTemplateTextMsg:向医助确认复诊日期或拨打电话0571-87030008}")
    private String reminderTemplateTextMsg;

    @Value("${wechat.message.linkMsg:<a data-miniprogram-appid=\"%s\" data-miniprogram-path=\"%s\">%s</a>}")
    private String linkMsg;


    @Value("${wechat.message.followupAppointmentCancelledTextMsg:您有一张复诊预约单已核销。}")
    private String followupAppointmentCancelledTextMsg;

    @Value("${wechat.message.followupAppointmentCancelledPath:pages/hospital/registerDetail?reserveId=%s&fromWechat=1}")
    private String followupAppointmentCancelledPath;

    @Value("${wechat.message.homepagePath:pages/tabBar/home}")
    private String homepagePath;

    @Value("${wechat.message.improveInformationPage:pages/center/completeInformation?fromWechat=1&isSurvey=%s&isFirstBind=%s&ucDoctorId=%s&doctorName=%s&doctorId=%s&agencyId=%s&remarks=%s}")
    private String improveInformationPage;

    @Value("${wechat.message.chatRoomPage:/pages/home/groupChatRoom/groupChatRoom?myChatName=%s&chatTitle=%s&groupId=%s&fromWechat=1}")
    private String chatRoomPage;

    @Value("${wechat.message.doctorPage:/pages/center/doctor/doctor-info?doctorUserId=%s&doctorId=%s&agencyId=%s&remarks=%s&fromWechat=1}")
    private String doctorPage;

    @Value("${wechat.message.offlineEmrPage:pages/center/illness/pre-illness?doctorId=%s&groupId=%s&fromWechat=1}")
    private String offlineEmrPage;

    @Value("${wechat.message.reservePage:/pages/hospital/registerDetail?reserveId=%s&fromWechat=1&reserveFlag=1}")
    private String reservePage;

    @Value("${wechat.message.sendProhibitStartTime:8}")
    private Integer sendProhibitStartTime;

    @Value("${wechat.message.sendProhibitEndTime:21}")
    private Integer sendProhibitEndTime;

    @Value("${mq.message.improveInformationDelayTopic:topId_improve_information_delay_topic}")
    private String improveInformationDelayTopic;


    @Value("${mq.message.improveInformationDelaySeconds:1800}")
    private long improveInformationDelaySeconds;

    @Value("${mq.message.healthInfoDelayTopic:topId_new_health_info_delay_topic}")
    private String healthInfoDelayTopic;

    @Value("${mq.message.healthInfoDelaySeconds:10800}")
    private long healthInfoDelaySeconds;

    @Value("${wechat.message.accountRoomPage:/pages/account/login/login?fromWechat=1&ucDoctorId=%s}")
    private String accountRoomPage;

    private String miniProgramAppId;

    public String getMiniProgramAppId() {
        return ConfigKeyUtil.getString("wachat.miniprogram.path.appid");
    }
}
