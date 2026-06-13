package com.drstrong.health.message.service.notice.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.digest.MD5;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.log.request.NoticePageQueryRequest;
import com.drstrong.health.log.vo.NoticePushVO;
import com.drstrong.health.message.dao.NoticeDetailDao;
import com.drstrong.health.message.dao.NoticeTypeDao;
import com.drstrong.health.message.entity.NoticeDetail;
import com.drstrong.health.message.fegin.IDoctorFeignClient;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.enums.SystemAlarmTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.message.service.ISendService;
import com.drstrong.health.message.service.notice.INoticeService;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zws
 * 医生端消息通知
 */
@Service
@Slf4j
public class NoticeServiceImpl implements INoticeService {

    @Autowired
    private NoticeTypeDao noticeTypeDao;
    @Autowired
    private NoticeDetailDao noticeDetailDao;
    @Autowired
    private LogFacade logFacade;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Resource(name = "systemAlarmEnterpriseWechatSendServiceImpl")
    private ISendService systemAlarmEnterpriseWechatSendServiceImpl;
    @Resource
    private RedisUtils redisUtils;

    private static final Integer NOTICE_MAX_LIMIT_DOCTOR = 500;
    private static final Long SUCCESS_CODE = 0L;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long doctorNoticeSend(NoticePushMqRequest noticePushMqRequest) {
        Long response = SUCCESS_CODE;
        log.info("存储参数noticePushMqRequest：{}", noticePushMqRequest);

        //保证只执行一次
        String redisValue = JSON.toJSONString(noticePushMqRequest);
        String redisKey = MD5.create().digestHex(redisValue);

        boolean existKey = !redisUtils.setIfAbsent(redisKey, redisValue, 60 * 5L);
        log.info("日志setNx结果:{}", existKey);
        if (existKey) {
            log.info("重复提交，已结束");
            return null;
        }

        try {
            Integer noticeTypeId = noticePushMqRequest.getNoticeTypeId();
            NoticeTypeEnum noticeTypeEnum = NoticeTypeEnum.getNoticeTypeEnumByType(noticeTypeId);
            switch (noticeTypeEnum) {
                case NOTICETYPE_DYNAMIC:
                    // 系统通知
                case NOTICETYPE_SYSTEM:
                    // 系统公告
                    response = this.doctorNoticeDynamicSend(noticePushMqRequest);
                    break;
                case OPERATE_ACTIVITY:
                    // 运营通知
                    this.doctorNoticeOperateActivitySend(noticePushMqRequest);
                    break;
                default:
                    log.info("没有该通知类型noticeType:{}", noticeTypeId);
                    throw new BusinessException("没有该通知类型");
            }
        } catch (Exception e) {
            systemAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.NOTICE_JOB.getValue(), JSON.toJSONString(noticePushMqRequest));
            log.error("mq通知推送失败", e);
            throw e;
        } finally {
            redisUtils.del(redisKey);
        }
        return response;
    }

    /**
     * 运营通知
     */
    private void doctorNoticeOperateActivitySend(NoticePushMqRequest noticePushMqRequest) {
        //1.mq运营通知推送参数校验
        this.checkParamNoticeOperateActivitySend(noticePushMqRequest);

        LambdaQueryWrapper<NoticeDetail> noticeDetailWrapper = Wrappers.<NoticeDetail>lambdaQuery()
                .eq(NoticeDetail::getNoticeTypeId, noticePushMqRequest.getNoticeTypeId())
                .eq(NoticeDetail::getNoticeDetailSendTime, noticePushMqRequest.getNoticeDetailSendTime())
                .eq(NoticeDetail::getNoticeDetailClientType, noticePushMqRequest.getNoticeDetailClientType())
                .eq(NoticeDetail::getBusinessId, noticePushMqRequest.getBusinessId())
                .orderByDesc(NoticeDetail::getNoticeDetailSendTime);
        List<NoticeDetail> noticeDetailList = noticeDetailDao.selectList(noticeDetailWrapper);
        log.info("查询运营通知是否重复结果:{}", noticeDetailList);
        //当没有发送过再存储通知
        if (CollUtil.isEmpty(noticeDetailList)) {
            //2.存储通知详情
            NoticeDetail noticeDetail = new NoticeDetail();
            BeanUtils.copyProperties(noticePushMqRequest, noticeDetail);
            noticeDetailDao.insert(noticeDetail);
            noticePushMqRequest.setBusinessId(String.valueOf(noticeDetail.getId()));

            //3.存储通知推送
            this.noticePush(noticePushMqRequest);
        }
    }

    /**
     * 系统通知
     */
    private Long doctorNoticeDynamicSend(NoticePushMqRequest noticePushMqRequest) {
        Long response = SUCCESS_CODE;
        log.info("系统通知");
        if (NoticeTypeEnum.NOTICETYPE_SYSTEM.getSource().equals(noticePushMqRequest.getNoticeDetailSource())) {
            // 对接中台消息中心 ， 系统通告
            response = doctorFeignClient.sendDoctorNoticeToMiddleGround(noticePushMqRequest).getData();
        } else {
            // 业务产生消息，系统消息
            doctorFeignClient.sendDoctorNotice(noticePushMqRequest);
        }
        return response;
    }

    /**
     * mq运营通知推送参数校验
     */
    private void checkParamNoticeOperateActivitySend(NoticePushMqRequest noticePushMqRequest) {
        Ensure.that(CharSequenceUtil.isNotEmpty(noticePushMqRequest.getNoticeDetailSource())).isTrue().orThrowBusinessException("通知来源为空");
        Ensure.that(Objects.nonNull(noticePushMqRequest.getNoticeDetailClientType())).isTrue().orThrowBusinessException("通知推送客户端类型为空");
        Ensure.that(Objects.nonNull(noticePushMqRequest.getNoticeTypeId())).isTrue().orThrowBusinessException("通知类型为空");
        Ensure.that(CharSequenceUtil.isNotEmpty(noticePushMqRequest.getNoticeDetailTitle())).isTrue().orThrowBusinessException("通知标题为空");
        Ensure.that(Objects.nonNull(noticePushMqRequest.getAccountType())).isTrue().orThrowBusinessException("接收人类型为空");
        Ensure.that(Objects.nonNull(noticePushMqRequest.getNoticeDetailSendTime())).isTrue().orThrowBusinessException("通知时间为空");
        Ensure.that(Objects.nonNull(noticePushMqRequest.getSendUcUserId())).isTrue().orThrowBusinessException("发送人用户中心id为空");
        Ensure.that(Objects.nonNull(noticePushMqRequest.getSendUcUserType())).isTrue().orThrowBusinessException("发送人类型为空");
    }

    /**
     * 处理消息推送数据
     */
    private void noticePush(NoticePushMqRequest noticePushMqRequest) {
        List<Long> ucUserIdList = Optional.ofNullable(noticePushMqRequest.getUcUserIdList()).orElse(new ArrayList<>());
        noticePushMqRequest.setUcUserIdList(ucUserIdList);

        if (CollUtil.isNotEmpty(ucUserIdList)) {
            log.info("log运营通知推送:{}", noticePushMqRequest);
            logFacade.doctorNoticePush(noticePushMqRequest);
        } else {
            //接收人集合为空时是全部该接收人类型
            Integer accountType = noticePushMqRequest.getAccountType();
            AccountTypeEnum accountTypeEnum = AccountTypeEnum.getByValue(accountType);
            switch (accountTypeEnum) {
                case DOCTOR:
                    //查找全部的有效医生账号
                    this.doctorNoticePush(noticePushMqRequest);
                    break;
                case PATIENT:
                    //todo
                    break;
                case ASSISTANT:
                    //todo
                    break;
                case DOCTOR_ASSISTANT:
                    //todo
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * 查找全部的有效医生账号并保存
     */
    private void doctorNoticePush(NoticePushMqRequest noticePushMqRequest) {
        List<Long> ucUserIdList = noticePushMqRequest.getUcUserIdList();
        PageRequestDTO pageRequestDTO = new PageRequestDTO();
        pageRequestDTO.setPageNo(1);
        pageRequestDTO.setPageSize(NOTICE_MAX_LIMIT_DOCTOR);
        Boolean hasNext;
        //每次消息推送存储最大为noticeMaxLimitDoctor
        do {
            PageResult<Long> ucDoctorIdPageResult = doctorFeignClient.getValid(pageRequestDTO).getData();
            log.info("医生查询，ucDoctorIdPageResult:{}", ucDoctorIdPageResult);
            ucUserIdList.clear();
            ucUserIdList.addAll(ucDoctorIdPageResult.getList());
            //校验推送医生，推送过则不推送
            ucUserIdList = this.verifyNoticePushLog(ucUserIdList, noticePushMqRequest);

            noticePushMqRequest.setUcUserIdList(ucUserIdList);
            if (CollUtil.isNotEmpty(ucUserIdList)) {
                log.info("log运营通知推送:{}", noticePushMqRequest);
                logFacade.doctorNoticePush(noticePushMqRequest);
            }

            hasNext = ucDoctorIdPageResult.getHasNext();
            pageRequestDTO.setPageNo(pageRequestDTO.getPageNo() + 1);
        } while (Boolean.TRUE.equals(hasNext));
    }

    /**
     * 校验推送医生，返回没用推送过的医生ucId
     */
    private List<Long> verifyNoticePushLog(List<Long> ucUserIdList, NoticePushMqRequest noticePushMqRequest) {
        NoticePageQueryRequest noticePageQueryRequest = new NoticePageQueryRequest();
        List<String> businessIdList = new ArrayList<>();
        businessIdList.add(noticePushMqRequest.getBusinessId());
        PageRequestDTO pageRequestDTO = new PageRequestDTO();
        pageRequestDTO.setPageNo(1);
        pageRequestDTO.setPageSize(ucUserIdList.size());
        noticePageQueryRequest.setUserIdList(ucUserIdList)
                .setAccountType(AccountTypeEnum.DOCTOR.getValue())
                .setBusinessIdList(businessIdList)
                .setPageRequestDTO(pageRequestDTO);
        //已推送过
        List<Long> pushUcUserIdList = Optional.ofNullable(logFacade.queryNotice(noticePageQueryRequest).getData())
                .map(PageResult::getList)
                .map(list -> list.stream().map(NoticePushVO::getUcUserId).collect(Collectors.toList()))
                .orElse(new ArrayList<>());
        log.info("已推送过医生ucUserId:{}", pushUcUserIdList);
        return ucUserIdList.stream().distinct().filter(ucUserId -> !pushUcUserIdList.contains(ucUserId)).collect(Collectors.toList());
    }

}
