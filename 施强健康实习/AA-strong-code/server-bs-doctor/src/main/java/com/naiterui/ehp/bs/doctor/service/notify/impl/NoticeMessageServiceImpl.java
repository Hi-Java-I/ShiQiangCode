package com.naiterui.ehp.bs.doctor.service.notify.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.BannerInfoResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.log.model.constant.NoticePushConstant;
import com.drstrong.health.log.model.request.NoticeQueryRequest;
import com.drstrong.health.log.request.NoticePageQueryRequest;
import com.drstrong.health.log.vo.NoticePushVO;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.MessageContentExtendDao;
import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.ehp.bp.utils.biz.AppJumpProtocol;
import com.naiterui.ehp.bs.doctor.constants.StringConstants;
import com.naiterui.ehp.bs.doctor.domain.NoticeDetail;
import com.naiterui.ehp.bs.doctor.enums.NoticeMessageEnum;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.CmsFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.LogFeignPlus;
import com.naiterui.ehp.bs.doctor.mapper.MessagePushHistoryMapper;
import com.naiterui.ehp.bs.doctor.mapper.NoticeDetailMapper;
import com.naiterui.ehp.bs.doctor.reponse.NoticeMessageResponse;
import com.naiterui.ehp.bs.doctor.request.NoticeMessageQueryRequest;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.notify.INoticeMessageService;
import com.naiterui.ehp.bs.doctor.vo.PAMessageVo;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeTypeVO;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/4/27 13:52
 */
@Service
@Slf4j
public class NoticeMessageServiceImpl implements INoticeMessageService {

    @Resource
    private MessagePushHistoryMapper messagePushHistoryMapper;
    @Resource
    private IDoctorService doctorService;
    @Resource
    private LogFeignPlus logFeignPlus;
    @Resource
    private NoticeDetailMapper noticeDetailMapper;
    @Resource
    private CmsFeignPlus cmsFeignPlus;

    // 消息模糊匹配文案信息
    @Value("#{'${doctor.message.push.history.content:}'.split(',')}")
    private List<String> contents;

    private static final String DEFAULT_MESSAGE_TITLE = "系统消息";

    // 公告下架状态
    public static final Integer OFF_ON_SHELF = 2;

    @Override
    public List<NoticeTypeVO> homeList() {
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        Ensure.that(doctor).isNotNull().orThrowBusinessException("为查询到医生信息");
        ArrayList<NoticeTypeVO> noticeTypeVOS = new ArrayList<>();

        // 未读消息
        List<MessagePushHistory> messagePushHistories = messagePushHistoryMapper.listUnreadMessage(doctor.getId(), contents);
        if (CollectionUtil.isNotEmpty(messagePushHistories)) {
            messagePushHistories.forEach(i -> noticeTypeVOS.add(buildNoticeTypeVO(i)));
        }
        // 未读公告
        List<NoticeVO> noticeDetails = listUnreadNotice(doctor, YesNoEnum.NO.getValue());
        if (CollectionUtil.isNotEmpty(noticeDetails)) {
            noticeDetails.forEach(i -> noticeTypeVOS.add(buildNoticeTypeVO(i)));
        }
        // 存在未读公告消息，返回未读的公告消息
        if (CollectionUtil.isNotEmpty(noticeTypeVOS)) {
            return noticeTypeVOS;
        }

        // 查询最近的一条公告
        NoticeVO noticeDetail = lastNotice(doctor);
        if (Objects.nonNull(noticeDetail)) {
            noticeTypeVOS.add(buildNoticeTypeVO(noticeDetail));
            return noticeTypeVOS;
        }

        // 查询最近一条消息
        MessagePushHistory messagePushHistory = messagePushHistoryMapper.getLastMessage(doctor.getId(), contents);
        if (Objects.nonNull(messagePushHistory)) {
            noticeTypeVOS.add(buildNoticeTypeVO(messagePushHistory));
            return noticeTypeVOS;
        }

        return Collections.emptyList();
    }

    @Override
    public NoticeMessageResponse list() {
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        Ensure.that(doctor).isNotNull().orThrowBusinessException("为查询到医生信息");
        NoticeMessageResponse response = new NoticeMessageResponse();
        // 查询最近的一条公告
        response.setNoticeVO(lastNotice(doctor));

        // 查询最近一条消息
        MessagePushHistory h = messagePushHistoryMapper.getLastMessage(doctor.getId(), contents);
        if (Objects.nonNull(h)){
            response.setPaMessageVo(PAMessageVo.builder().id(h.getId()).content(h.getContent()).title(StringUtils.isBlank(h.getTitle()) ? DEFAULT_MESSAGE_TITLE : h.getTitle())
                    .sysTime(h.getCreatedAt().getTime()).isRead(h.getIsRead())
                    .contentExtend(StringUtils.isNotEmpty(h.getContentExtend()) ? JSONObject.parseObject(h.getContentExtend(), MessageContentExtendDao.class) : null).build());
        }
        return response;
    }

    @Override
    public PageResult<NoticeVO> noticePage(NoticeMessageQueryRequest request) {
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        Ensure.that(doctor).isNotNull().orThrowBusinessException("为查询到医生信息");
        List<NoticeVO> noticeDetails = listUnreadNotice(doctor, null);

        // 公告消息需要跨库查询，每个医生数据量不大，手动分页
        List<NoticeVO> list = noticeDetails.stream()
                .filter(i -> StringUtils.isEmpty(request.getTitle()) || i.getNoticeInfoTitle().contains(request.getTitle()))
                // 筛选时间段内的公告
                .filter(i -> {
                    if (Objects.isNull(request.getStartDate()) && Objects.isNull(request.getEndDate())) {
                        return true;
                    }
                    LocalDate date = Instant.ofEpochMilli(i.getNoticeInfoSendTime()).atZone(ZoneId.systemDefault()).toLocalDate();
                    if (Objects.isNull(request.getStartDate())) {
                        return !date.isAfter(request.getEndDate());
                    }
                    if (Objects.isNull(request.getEndDate())) {
                        return !date.isBefore(request.getStartDate());
                    }
                    return !date.isAfter(request.getEndDate()) && !date.isBefore(request.getStartDate());
                })
                .sorted(Comparator.comparing(NoticeVO::getNoticeInfoSendTime).reversed())
                .skip((long) (request.getPageNo() - 1) * request.getPageSize()).limit(request.getPageSize())
                .collect(Collectors.toList());
        List<Long> collect = list.stream().map(NoticeVO::getBusinessId).map(Long::valueOf).collect(Collectors.toList());
        List<BannerInfoResponse> bannerInfoResponses = cmsFeignPlus.listByIds(collect);
        if (CollUtil.isNotEmpty(bannerInfoResponses)) {
            bannerInfoResponses.stream().collect(Collectors.toMap(BannerInfoResponse::getId, BannerInfoResponse::getImgUrl, (k1, k2) -> k1))
                    .forEach((k, v) -> list.stream().filter(i -> i.getBusinessId().equals(String.valueOf(k))).forEach(i -> i.setImgUrl(v)));
        }
        return new PageResult<>(list, noticeDetails.size(), request.getPageSize(), request.getPageNo());
    }

    @Override
    public void noticeRead(Long id) {
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        Ensure.that(doctor).isNotNull().orThrowBusinessException("为查询到医生信息");
        // 传了id只修改单条记录
        NoticeQueryRequest request = new NoticeQueryRequest();
        request.setAccountType(AccountTypeEnum.DOCTOR.getValue());
        request.setUserId(doctor.getUcUserId());
        request.setSource(NoticePushConstant.SOURCE_DOCTOR_OPERATE_ACTIVITY);
        if (Objects.nonNull(id)) {
            request.setBusinessId(String.valueOf(id));
            logFeignPlus.isRead(request);
            return;
        }
        // 没传id已读全部未读消息
        List<NoticePushVO> noticePushVOS = queryNotice(doctor, YesNoEnum.NO.getValue(), Integer.MAX_VALUE);
        if (CollectionUtil.isEmpty(noticePushVOS)) {
            return;
        }
        List<String> businessIds = noticePushVOS.stream().map(NoticePushVO::getBusinessId).collect(Collectors.toList());
        request.setBusinessIdList(businessIds);
        logFeignPlus.isRead(request);
    }

    private void readByBusinessIds(Long ucDoctorId, List<String> businessIds) {
        if (CollUtil.isEmpty(businessIds)) {
            return;
        }
        NoticeQueryRequest request = new NoticeQueryRequest();
        request.setAccountType(AccountTypeEnum.DOCTOR.getValue());
        request.setUserId(ucDoctorId);
        request.setSource(NoticePushConstant.SOURCE_DOCTOR_OPERATE_ACTIVITY);
        request.setBusinessIdList(businessIds);
        logFeignPlus.isRead(request);
    }

    @Override
    public PageResult<PAMessageVo> messagePage(NoticeMessageQueryRequest request) {
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        Ensure.that(doctor).isNotNull().orThrowBusinessException("为查询到医生信息");
        request.setDoctorId(doctor.getId());
        // 分页查询消息
        Page<MessagePushHistory> page = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<MessagePushHistory> historyIPage = messagePushHistoryMapper.page(page, request, contents);
        // 已读不可点击的消息
        List<Long> ids = historyIPage.getRecords().stream().filter(i -> !i.getContent().contains(StringConstants.MESSAGE_CLICKABLE_TAGS))
                .map(MessagePushHistory::getId).collect(Collectors.toList());
        this.messageRead(ids);
        List<PAMessageVo> list = historyIPage.getRecords().stream()
                .map(h -> PAMessageVo.builder().id(h.getId())
                        .content(h.getContent()).sysTime(h.getCreatedAt().getTime()).title(StringUtils.isBlank(h.getTitle()) ? DEFAULT_MESSAGE_TITLE : h.getTitle())
                        .isRead(ids.contains(h.getId()) ? YesNoEnum.YES.getValue() : h.getIsRead())
                        .contentExtend(StringUtils.isNotEmpty(h.getContentExtend()) ? JSONObject.parseObject(h.getContentExtend(), MessageContentExtendDao.class) : null).build())
                .collect(Collectors.toList());
        return new PageResult<>(list, (int) historyIPage.getTotal(), (int) historyIPage.getSize(), (int) historyIPage.getCurrent());
    }

    @Override
    public void messageRead(List<Long> ids) {
        Doctor doctor = doctorService.getDoctorByUcId(UserUtil.getUserId());
        Ensure.that(doctor).isNotNull().orThrowBusinessException("为查询到医生信息");

        LambdaUpdateWrapper<MessagePushHistory> updateWrapper = new LambdaUpdateWrapper<MessagePushHistory>()
                .set(MessagePushHistory::getIsRead, DelFlagEnum.YES.getValue())
                .eq(MessagePushHistory::getDoctorId, doctor.getId())
                .in(CollectionUtil.isNotEmpty(ids), MessagePushHistory::getId, ids);
        messagePushHistoryMapper.update(null, updateWrapper);
    }

    private NoticeTypeVO buildNoticeTypeVO(MessagePushHistory messagePushHistory) {
        NoticeTypeVO noticeTypeVO = new NoticeTypeVO();
        noticeTypeVO.setTitle(StringUtils.isBlank(messagePushHistory.getTitle()) ? DEFAULT_MESSAGE_TITLE : messagePushHistory.getTitle());
        noticeTypeVO.setSendTime(messagePushHistory.getCreatedAt().getTime());
        noticeTypeVO.setType(NoticeMessageEnum.MESSAGE.getType());
        return noticeTypeVO;
    }


    private NoticeTypeVO buildNoticeTypeVO(NoticeVO noticeVO) {
        NoticeTypeVO noticeTypeVO = new NoticeTypeVO();
        noticeTypeVO.setTitle(noticeVO.getNoticeInfoTitle());
        noticeTypeVO.setSendTime(noticeVO.getNoticeInfoSendTime());
        noticeTypeVO.setType(NoticeMessageEnum.NOTICE.getType());
        try {
            noticeTypeVO.setLinkUrl(AppJumpProtocol.DR_WEB.parse());
        } catch (Exception e) {
            throw new BusinessException(e);
        }
        return noticeTypeVO;
    }

    private List<NoticePushVO> queryNotice(Doctor doctor, Integer isRead, Integer size) {
        NoticePageQueryRequest noticePageQueryRequest = new NoticePageQueryRequest();
        List<Long> ucUserIdList = new ArrayList<>();
        ucUserIdList.add(doctor.getUcUserId());
        noticePageQueryRequest.setUserIdList(ucUserIdList)
                .setAccountType(AccountTypeEnum.DOCTOR.getValue())
                .setIsRead(isRead)
                .setSource(NoticePushConstant.SOURCE_DOCTOR_OPERATE_ACTIVITY)
                .setPageSize(size);
        PageResult<NoticePushVO> noticePushVoPageResult = logFeignPlus.queryNotice(noticePageQueryRequest);
        return Optional.ofNullable(noticePushVoPageResult).map(PageResult::getList).orElse(new ArrayList<>());
    }

    private List<NoticeVO> listUnreadNotice(Doctor doctor, Integer isRead) {
        // 查询公告发送记录
        List<NoticePushVO> noticePushVOList = queryNotice(doctor, isRead, Integer.MAX_VALUE);
        List<Long> businessIds = noticePushVOList.stream().map(NoticePushVO::getBusinessId).map(Long::valueOf).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(noticePushVOList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<NoticeDetail> noticeDetailWrapper = Wrappers.<NoticeDetail>lambdaQuery()
                .in(NoticeDetail::getId, businessIds)
                .eq(NoticeDetail::getNoticeTypeId, NoticeTypeEnum.OPERATE_ACTIVITY.getCode());
        // 查询公告详情
        List<NoticeDetail> noticeDetails = noticeDetailMapper.selectList(noticeDetailWrapper);
        List<NoticeVO> noticeVOS = NoticeVO.buildList(noticePushVOList, noticeDetails);
        List<Long> collect = noticeDetails.stream().map(NoticeDetail::getBusinessId).map(Long::valueOf).collect(Collectors.toList());
        List<BannerInfoResponse> bannerInfoResponses = cmsFeignPlus.listByIds(collect);
        if (CollectionUtil.isEmpty(bannerInfoResponses)) {
            return noticeVOS;
        }
        ArrayList<String> notReadIds = new ArrayList<>();
        Map<String, NoticeVO> noticeVOMap = noticeVOS.stream().collect(Collectors.toMap(NoticeVO::getBusinessId, i -> i, (v1, v2) -> v1));
        for (BannerInfoResponse bannerInfoResponse : bannerInfoResponses) {
            // 已下架 && 未读  处理已读标志
            NoticeVO noticeVO = noticeVOMap.get(bannerInfoResponse.getId().toString());
            if (OFF_ON_SHELF.equals(bannerInfoResponse.getStatus()) && Objects.nonNull(noticeVO) && YesNoEnum.NO.getValue().equals(noticeVO.getIsRead())) {
                notReadIds.add(String.valueOf(noticeVO.getNoticeDetailId()));
            }
        }
        if (CollUtil.isNotEmpty(notReadIds)) {
            // 异步处理下架的公告标记已读
            CompletableFuture.runAsync(() -> this.readByBusinessIds(doctor.getUcUserId(), notReadIds));
            noticeVOS.forEach(i -> {
                if (notReadIds.contains(String.valueOf(i.getNoticeDetailId()))) {
                    i.setIsRead(YesNoEnum.YES.getValue());
                }
            });
        }
        if (YesNoEnum.NO.getValue().equals(isRead)){
            return noticeVOS.stream().filter(i -> !notReadIds.contains(i.getBusinessId())).collect(Collectors.toList());
        }
        return noticeVOS;
    }

    private NoticeVO lastNotice(Doctor doctor) {
        List<NoticePushVO> noticePushVOList = queryNotice(doctor, null, 1);
        NoticePushVO noticePushVO = noticePushVOList.stream().findFirst().orElse(null);
        log.info("最近一条公告noticePushVO:{}", noticePushVO);

        //查询通知详情
        if (Objects.isNull(noticePushVO)) {
            return null;
        }
        LambdaQueryWrapper<NoticeDetail> noticeDetailWrapper = Wrappers.<NoticeDetail>lambdaQuery()
                .eq(NoticeDetail::getId, noticePushVO.getBusinessId());
        // 查询详情
        NoticeDetail noticeDetail = this.noticeDetailMapper.selectOne(noticeDetailWrapper);
        if (Objects.isNull(noticeDetail)) {
            return null;
        }
        NoticeVO noticeVO = NoticeVO.buildVo(noticePushVO, noticeDetail);
        List<BannerInfoResponse> bannerInfoResponses = cmsFeignPlus.listByIds(Collections.singletonList(Long.valueOf(noticeDetail.getBusinessId())));
        if (CollectionUtil.isNotEmpty(bannerInfoResponses) && Objects.nonNull(noticeVO)) {
            BannerInfoResponse bannerInfoResponse = bannerInfoResponses.get(0);
            noticeVO.setImgUrl(bannerInfoResponse.getImgUrl());
            // 已下架 && 未读  处理已读标志
            if (OFF_ON_SHELF.equals(bannerInfoResponse.getStatus()) && YesNoEnum.NO.getValue().equals(noticePushVO.getIsRead())) {
                this.noticeRead(noticeDetail.getId());
                noticeVO.setIsRead(YesNoEnum.YES.getValue());
            }
        }
        return noticeVO;
    }

}
