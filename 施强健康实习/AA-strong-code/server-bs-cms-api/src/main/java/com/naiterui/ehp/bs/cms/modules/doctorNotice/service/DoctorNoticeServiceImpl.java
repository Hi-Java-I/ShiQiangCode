package com.naiterui.ehp.bs.cms.modules.doctorNotice.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.message.mq.constant.DoctorNoticePushContentTemplate;
import com.drstrong.health.message.mq.enums.NoticeSystemTypeEnum;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.naiterui.ehp.bp.domain.BannerInfo;
import com.naiterui.ehp.bs.cms.modules.app.mapper.BannerMapper;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import com.naiterui.ehp.bs.cms.modules.user.vo.LicenceVO;
import com.xxl.job.core.context.XxlJobHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zws
 * 医生通知
 */
@Service
@Slf4j
public class DoctorNoticeServiceImpl implements IDoctorNoticeService {

    @Autowired
    private IDoctorService doctorService;
    @Autowired
    MqMessageHandler mqMessageHandler;
    @Autowired
    private BannerMapper bannerMapper;
    @Value("${message.notice.topic}")
    private String messageDoctorNoticeTopic;
    @Value("${message.notice.doctor.tag}")
    private String messageDoctorNoticeTag;


    @Override
    public void noticeDoctorIdentityCardExpire(List<Integer> doctorIdentityCardExpireDayList) {
        log.info("医生身份证到期通知参数,doctorIdentityCardExpireDayList:{}", doctorIdentityCardExpireDayList);
        if (CollUtil.isNotEmpty(doctorIdentityCardExpireDayList)) {
            //查询身份证到期的医生
            List<LicenceVO> licenceVOList = doctorService.getIdCardExpireMapByDoctorIdentityCardExpireDayList(doctorIdentityCardExpireDayList);
            XxlJobHelper.log("身份证到期的医生:{}", licenceVOList);
            log.info("身份证到期的医生:{}", licenceVOList);
            Map<Integer, List<LicenceVO>> expireDayMap = licenceVOList.stream().collect(Collectors.groupingBy(LicenceVO::getExpireDay));
            //不通时间类型类型
            Date sendTime = new Date();
            for (Integer expireDay : doctorIdentityCardExpireDayList) {
                List<LicenceVO> expireDayDoctorList = expireDayMap.get(expireDay);
                if (CollUtil.isNotEmpty(expireDayDoctorList) && CollUtil.isNotEmpty(licenceVOList)) {
                    //发送该时间类型的身份证到期mq
                    List<Long> ucDoctorIdList = expireDayDoctorList.stream().map(LicenceVO::getUcDoctorId).collect(Collectors.toList());
                    NoticePushMqRequest noticePushMqRequest = new NoticePushMqRequest();
                    String title = String.format(DoctorNoticePushContentTemplate.DYNAMIC_ID_CARD_EXPIRE, expireDay);
                    noticePushMqRequest.setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_DYNAMIC.getCode())
                            .setUcUserIdList(ucDoctorIdList)
                            .setNoticeDetailSource(NoticeSystemTypeEnum.ACCOUNT_INFORMATION.getDes())
                            .setNoticeDetailTitle(title)
                            .setNoticeDetailSendTime(sendTime);
                    BaseMessage baseMessage = this.getMessageBaseMqMsgInstance(noticePushMqRequest);
                    mqMessageHandler.sendMsg(messageDoctorNoticeTopic, messageDoctorNoticeTag, baseMessage);
                }
            }
        }
    }

    @Override
    public void noticeDoctorOperateActivity(BannerInfo bannerInfo) {
        try {
            // 轮播图或弹窗状态改为上线时触发
            XxlJobHelper.log("开始的运营活动:{}", bannerInfo);
            log.info("开始的运营活动:{}", bannerInfo);

            if (Objects.nonNull(bannerInfo)) {
                NoticePushMqRequest noticePushMqRequest = new NoticePushMqRequest();
                noticePushMqRequest.setNoticeDetailSource(NoticeTypeEnum.OPERATE_ACTIVITY.getSource())
                        .setNoticeDetailClientType(AccountTypeEnum.DOCTOR.getValue())
                        .setNoticeTypeId(NoticeTypeEnum.OPERATE_ACTIVITY.getCode())
                        .setNoticeDetailTitle(bannerInfo.getTitle())
                        .setAccountType(AccountTypeEnum.DOCTOR.getValue())
                        .setNoticeDetailSendTime(bannerInfo.getStartTime())
                        .setSendUcUserId(0L)
                        .setSendUcUserType(0)
                        .setBusinessId(String.valueOf(bannerInfo.getId()))
                        .setNoticeDetailTitle(bannerInfo.getTitle())
                        .setNoticeDetailCoverImg(bannerInfo.getTargetUrl());
                BaseMessage baseMessage = this.getMessageBaseMqMsgInstance(noticePushMqRequest);
                mqMessageHandler.sendMsg(messageDoctorNoticeTopic, messageDoctorNoticeTag, baseMessage);
            }
        } catch (Exception e) {
            log.error("推送轮播图或弹窗失败", e);
        }
    }

    public BaseMessage getMessageBaseMqMsgInstance(NoticePushMqRequest noticePushMqRequest) {
        BaseMessage baseMessage = new BaseMessage();
        String content = JSONUtil.toJsonStr(noticePushMqRequest);
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }
}
