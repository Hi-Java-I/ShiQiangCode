package com.naiterui.ehp.bs.cms.modules.represent.job;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.constant.NoticeDetailConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.naiterui.ehp.bs.cms.modules.doctorNotice.mapper.NoticeDetailMapper;
import com.naiterui.ehp.bs.cms.modules.doctorNotice.vo.NoticeDetailVO;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.SalesManagerMapper;
import com.naiterui.ehp.bs.cms.modules.represent.vo.OpenReservationHistoryDoctorVO;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2023/8/26
 */
@Slf4j
@Component
public class OpenReservationHistoryDoctorJob {

    @Autowired
    private SalesManagerMapper salesManagerMapper;
    @Autowired
    private NoticeDetailMapper noticeDetailMapper;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Autowired
    private LogFacade logFacade;

    @Value("${no.consultation.time}")
    private String noConsultationTime;

    @XxlJob(value = "openReservationHistoryDoctor")
    public void generateWaitDealHistoryDoctorData() {
        log.info("generateWaitDealHistoryDoctorData---start---->");
        try {
            List<OpenReservationHistoryDoctorVO> dataList = salesManagerMapper.getWaitDealHistoryDoctorData(noConsultationTime);
            if (CollUtil.isEmpty(dataList)) {
                log.info("generateWaitDealHistoryDoctorData没有数据需要处理");
                return;
            }
            Map<Long, List<OpenReservationHistoryDoctorVO>> map = dataList.stream().collect(Collectors.groupingBy(OpenReservationHistoryDoctorVO::getBusinessId));
            List<BsUserInfoVO> bsUserInfoVoList = getBsUserInfoListByIdSet(map.keySet());
            List<Long> ucUserIdList = bsUserInfoVoList.stream().map(BsUserInfoVO::getUcUserId).collect(Collectors.toList());
            List<Long> haveCreateNoticeUcUserIdList = noticeDetailMapper.queryHaveCreateNoticeUcUserId(ucUserIdList);
            for (Long businessId : map.keySet()) {
                BsUserInfoVO bsUserInfoVo = bsUserInfoVoList.stream().filter(item -> Objects.equals(businessId, item.getId())).findFirst().orElse(new BsUserInfoVO());
                Long ucUserId = bsUserInfoVo.getUcUserId();
                if (haveCreateNoticeUcUserIdList.contains(ucUserId)) {
                    log.info("ucUserId为：{}的BD已生成通知", ucUserId);
                    continue;
                }

                List<OpenReservationHistoryDoctorVO> list = map.get(businessId);
                List<Long> doctorIdList = list.stream().map(OpenReservationHistoryDoctorVO::getDoctorId).collect(Collectors.toList());
                NoticeDetailVO vo = buildNoticeDetailVO(doctorIdList, ucUserId);
                noticeDetailMapper.insertNoticeDetail(vo);
                buildNoticePush(vo);
            }
        } catch (Exception e) {
            XxlJobHelper.handleFail("明日就诊工单定时任务异常，请查看日志并处理");
            log.error("generateWaitDealHistoryDoctorData fail", e);
        }
        log.info("generateWaitDealHistoryDoctorData---end---->");
    }

    private NoticeDetailVO buildNoticeDetailVO(List<Long> doctorIdList, Long ucUserId) {
        NoticeDetailVO vo = new NoticeDetailVO();
        vo.setNoticeDetailTitle(NoticeDetailConstant.NOTICE_DETAIL_TITLE_SYSTEM);
        String doctorIdListStr = doctorIdList.stream().map(Object::toString).collect(Collectors.joining(","));
        vo.setNoticeDetailContent(doctorIdListStr);
        vo.setNoticeDetailSendTime(new Date());
        vo.setNoticeDetailSource(NoticeTypeEnum.NOTICETYPE_SYSTEM_NOTICE.getSource());
        vo.setNoticeDetailClientType(NoticeDetailConstant.NOTICE_DETAIL_CLIENT_TYPE_BD);
        vo.setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_SYSTEM_NOTICE.getCode());
        vo.setNoticeUserId(ucUserId);
        vo.setBusinessId(ucUserId);
        return vo;
    }

    private List<BsUserInfoVO> getBsUserInfoListByIdSet(Set<Long> keySet) {
        List<BsUserInfoVO> list = new ArrayList<>();
        Result<List<BsUserInfoVO>> result = ucUserFacade.selectByIds(new ArrayList<>(keySet));
        if (result != null && result.isSuccess() && CollUtil.isNotEmpty(result.getData())) {
            list = result.getData();
        }
        return list;
    }

    /**
     * 存储消息未读
     * @param vo
     */
    private void buildNoticePush(NoticeDetailVO vo) {
        NoticePushMqRequest noticePushMqRequest = new NoticePushMqRequest();
        noticePushMqRequest.setUcUserIdList(Collections.singletonList(vo.getNoticeUserId()));
        noticePushMqRequest.setNoticeDetailSource(vo.getNoticeDetailSource());
        noticePushMqRequest.setBusinessId(vo.getId());
        noticePushMqRequest.setNoticeDetailSendTime(new Date());
        noticePushMqRequest.setAccountType(AccountTypeEnum.ASSISTANT.getValue());
        noticePushMqRequest.setSendUcUserType(AccountTypeEnum.ASSISTANT.getValue());
        noticePushMqRequest.setSendUcUserId(0L);
        logFacade.doctorNoticePush(noticePushMqRequest);
    }

}
