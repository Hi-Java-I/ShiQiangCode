package com.drstrong.health.user.properties.activity;

import com.ctrip.framework.apollo.spring.annotation.ApolloJsonValue;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
public class ActivityProperties {

    @ApolloJsonValue("${recommend.doctor.project.ids:[1]}")
    private List<Long> projectIds;

    /**
     * 职业女性项目ID
     */
    @Value("${professional.women.project.id:1}")
    private Long professionalWomenProjectId;
    /**
     * 更年期项目ID
     */
    @Value("${climacteric.project.id:3}")
    private Long climactericProjectId;
    /**
     * 更年期项目ID
     */
    @Value("${climacteric.orgId.id:50}")
    private Long climactericOrgId;
    /**
     * 更年期项目患者量表数量
     */
    @Value("${climacteric.scaleCount:3}")
    private Integer climactericScaleCount;


    /**
     * 职业女性量表未填提醒mq topic
     */
    @Value("${user.proWomenScale.not.filled.remind.rocketmq.topic}")
    private String proWomenScaleNotFilledRemindTopic;
    /**
     * 更年期量表未填提醒mq topic
     */
    @Value("${user.climacteric.not.filled.remind.rocketmq.topic}")
    private String climactericScaleNotFilledRemindTopic;

    /**
     * 延时时间 24小时
     */
    @Value("${user.proWomenScale.not.filled.remind.rocketmq.delay-seconds:86400}")
    private Long proWomenScaleNotFilledRemindDelaySeconds;
    /**
     * 更年期延时时间
     */
    @Value("${user.climacteric.not.filled.remind.rocketmq.delay-seconds:86400}")
    private Long climactericScaleNotFilledRemindDelaySeconds;

    /**
     * 知乐海报url
     */
    @Value("${zhile.poster.url:https://filetest.drstrong.cn/images/static/poster/zhile_poster.jpg}")
    private String zhiLePosterUrl;

    /**
     * 客服二维码
     */
    @Value("${customer.service.qr.code:https://filetest.drstrong.cn/images/static/customerService/3fe371750ffeebb62cc373154cf89bb2.jpg}")
    private String customerServiceQRCode;

    @Value("${scale.wx.msg.platform:2}")
    private Integer platformId = 2;

    /**
     * 量表填写提醒模板id
     */
    @Value("${scale.fill.remind.msg.templateId:34}")
    private Integer scaleFillRemindMsgTemplateId;

    /**
     * 量表填写页
     */
    @Value("${activity.scale.fill.page:/pages/clubMonitor/login/index?fromWechat=1&act=%s&org=%s}")
    private String activityScaleFillPage;
    @Value("${activity.scale.fill.page.climacteric:/pages/common/surveyCenter?surveyId=%s&resultId=%s&fromWechat=1}")
    private String activityScaleFillClimactericPage;

    @Value("${scale.remind.join.msg:邀请您参与%s，赶快来参与吧}")
    private String scaleRemindJoinMsg;

    @Value("${third.party.scale.remind.join.msg:为了便于了解您目前的情况，请您及时填写健康随访量表。}")
    private String thirdPartyScaleRemindJoinMsg;

    /**
     * 精神问题tagIds
     */
    @ApolloJsonValue("${scale.mental.issues.tagIds:[1,2,3]}")
    private List<Long> scaleMentalIssuesTagIds;

    /**
     * 生殖问题tagIds
     */
    @ApolloJsonValue("${scale.reproductive.issues.tagIds:[4,5,6]}")
    private List<Long> scaleReproductiveIssuesTagIds;

    /**
     * 发送量表结果卡片兼容性开关
     */
    @Value("${send.scale.result.card.msg.switch:false}")
    private Boolean sendScaleResultCardMsgSwitch;

    /**
     * 量表结果url
     */
    @Value("${scale.result.url.config:https://letao.cnstrong.cn/survey-center-mobile/#/survey?surveyId=%s&mode=readPretty&resultId=%s&userId=203004}")
    private String scaleResultUrlConfig;

    /**
     * 发送量表结果卡片兼容性开关
     */
    @Value("${send.scale.result.card.msg.switch.gnq:true}")
    private Boolean sendGnqScaleResultCardMsgSwitch;

    /**
     * 职业女性项目ID，职业女性触达项目ID
     */
    @Value("#{'${default.show.doctor.List:1,7}'.split(',')}")
    private List<Long> defaultShowDoctorList;

    /**
     * 首页展示量表填写的项目
     */
    @Value("#{'${default.show.project.List:1}'.split(',')}")
    private List<Long> defaultShowProjectList;
}
