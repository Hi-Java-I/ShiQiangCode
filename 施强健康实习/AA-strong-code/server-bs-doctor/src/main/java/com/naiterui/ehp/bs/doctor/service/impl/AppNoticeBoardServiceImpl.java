package com.naiterui.ehp.bs.doctor.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.NoticeTypeEnum;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.naiterui.ehp.bs.doctor.domain.AppNoticeBoard;
import com.naiterui.ehp.bs.doctor.enums.NoticeSystemTypeEnum;
import com.naiterui.ehp.bs.doctor.mapper.AppNoticeBoardMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.UcUserFacadePlus;
import com.naiterui.ehp.bs.doctor.service.AppNoticeBoardService;
import com.naiterui.ehp.bs.doctor.service.IMessagePushHistoryService;
import com.naiterui.ehp.bs.doctor.vo.NoticeBoardInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description AppNoticeBoardServiceImpl
 * @since 2025/3/13
 */
@Service
@Slf4j
public class AppNoticeBoardServiceImpl extends ServiceImpl<AppNoticeBoardMapper, AppNoticeBoard> implements AppNoticeBoardService {

    @Resource
    private AppNoticeBoardMapper appNoticeBoardMapper;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IMessagePushHistoryService messagePushHistoryService;

    @Value("${send.project.message:false}")
    private boolean sendProjectMessage;

    @Value("#{'${not.send.project.message}'.split(',')}")
    private List<String> projectCodes;

    /**
     * 发送医生通知栏通知
     *
     * @param sendAppNoticeReq
     */
    @Override
    public void saveProjectNotice(SendAppNoticeReq sendAppNoticeReq) {
        log.info("发送应用通知栏消息,sendAppNoticeReq:{}", JSON.toJSONString(sendAppNoticeReq));
        if (CollectionUtils.isEmpty(sendAppNoticeReq.getUcUserIds()) || Objects.isNull(sendAppNoticeReq.getNoticeType())) {
            return;
        }
        NoticeTypeEnum noticeTypeInfo = NoticeTypeEnum.getNameByType(sendAppNoticeReq.getNoticeType());
        if (Objects.isNull(noticeTypeInfo)) {
            log.warn("noticeTypeInfo is null,sendAppNoticeReq:{}", JSON.toJSONString(sendAppNoticeReq));
            return;
        }
        Date date = new Date();
        List<AppNoticeBoard> appNoticeBoardList = this.baseMapper.selectList(new LambdaQueryWrapper<AppNoticeBoard>()
                .in(AppNoticeBoard::getUcUserId, sendAppNoticeReq.getUcUserIds())
                .eq(AppNoticeBoard::getNoticeType, sendAppNoticeReq.getNoticeType())
                .eq(AppNoticeBoard::getBussinessId, sendAppNoticeReq.getBussinessId())
                .eq(AppNoticeBoard::getDelFlag, DelFlagEnum.NO.getValue()));
        log.info("saveProjectNotice appNoticeBoardList:{}", JSON.toJSONString(appNoticeBoardList));
        if (sendAppNoticeReq.getJoinProjectFlag()) {
            //加入项目
            Set<Long> ucIds = appNoticeBoardList.stream().map(AppNoticeBoard::getUcUserId).collect(Collectors.toSet());
            sendAppNoticeReq.setUcUserIds(sendAppNoticeReq.getUcUserIds().stream().filter(s -> !ucIds.contains(s)).collect(Collectors.toList()));
            if (CollectionUtils.isEmpty(sendAppNoticeReq.getUcUserIds())) {
                return;
            }
            List<AppNoticeBoard> boards = Lists.newArrayList();
            for (Long ucUserId : sendAppNoticeReq.getUcUserIds()) {
                AppNoticeBoard appNoticeBoard = AppNoticeBoard.builder()
                        .userType(sendAppNoticeReq.getUserType())
                        .ucUserId(ucUserId)
                        .noticeType(noticeTypeInfo.getType())
                        .bussinessId(sendAppNoticeReq.getBussinessId())
                        .readFlag(AppNoticeBoard.NOTICE_READ_NOT_FLAG)
                        .createdAt(date)
                        .changedAt(date)
                        .createdBy(sendAppNoticeReq.getOperator())
                        .changedBy(sendAppNoticeReq.getOperator())
                        .build();
                boards.add(appNoticeBoard);
            }
            saveBatch(boards);
            // 消息通知
            ActivityManageInfoResponse projectDetail = ucUserFacadePlus.getProjectDetail(sendAppNoticeReq.getBussinessId());
            if (Objects.isNull(projectDetail)) {
                return;
            }
            // 兼容性考虑，发送加入项目的消息通知增加开关，合并release时可以去除
            if (sendProjectMessage && !projectCodes.contains(projectDetail.getProjectCode())) {
                messagePushHistoryService.sendProjectDoctorNotice(sendAppNoticeReq.getUcUserIds(), projectDetail);
            }
        } else {
            //退出项目
            if (CollectionUtils.isEmpty(appNoticeBoardList)) {
                return;
            }
            for (AppNoticeBoard appNoticeBoard : appNoticeBoardList) {
                appNoticeBoard.setDelFlag(DelFlagEnum.YES.getValue());
                appNoticeBoard.setChangedAt(date);
                appNoticeBoard.setChangedBy(sendAppNoticeReq.getOperator());
            }
            updateBatchById(appNoticeBoardList);
        }
    }

    /**
     * 更新医生通知已读状态
     *
     * @param noticeId
     */
    @Override
    public void updateNoticeRead(Long noticeId) {
        AppNoticeBoard appNoticeBoard = appNoticeBoardMapper.selectById(noticeId);
        if (Objects.isNull(appNoticeBoard)) {
            log.warn("appNoticeBoard is null,noticeId:{}", noticeId);
            return;
        }
        if (Objects.equals(appNoticeBoard.getReadFlag(), AppNoticeBoard.NOTICE_READ_FLAG)) {
            log.info("appNoticeBoard is read,noticeId:{}", noticeId);
            return;
        }
        appNoticeBoard.setReadFlag(AppNoticeBoard.NOTICE_READ_FLAG);
        appNoticeBoard.setChangedBy(UserUtil.getUserId());
        appNoticeBoard.setChangedAt(new Date());
        appNoticeBoardMapper.updateById(appNoticeBoard);
    }

    /**
     * 查询医生通知栏
     *
     * @return
     */
    @Override
    public NoticeBoardInfoVO getNoticeBoardInfo(Integer noticeType, Long ucUserId, Integer roleId) {
        AppNoticeBoard appNoticeBoard = appNoticeBoardMapper.selectOne(new LambdaQueryWrapper<AppNoticeBoard>()
                .eq(AppNoticeBoard::getUcUserId, ucUserId)
                .eq(AppNoticeBoard::getUserType, roleId)
                .eq(AppNoticeBoard::getNoticeType, noticeType)
                .eq(AppNoticeBoard::getReadFlag, AppNoticeBoard.NOTICE_READ_NOT_FLAG)
                .eq(AppNoticeBoard::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(AppNoticeBoard::getCreatedAt)
                .last("limit 1"));
        if (Objects.isNull(appNoticeBoard)) {
            return null;
        }
        NoticeTypeEnum noticeTypeEnum = NoticeTypeEnum.getNameByType(appNoticeBoard.getNoticeType());
        if (Objects.isNull(noticeTypeEnum)) {
            return null;
        }
        ActivityManageInfoResponse projectDetail = ucUserFacadePlus.getProjectDetail(appNoticeBoard.getBussinessId());
        if (Objects.isNull(projectDetail)) {
            return null;
        }
        return NoticeBoardInfoVO.builder()
                .noticeId(appNoticeBoard.getId())
                .noticeType(appNoticeBoard.getNoticeType())
                .title(noticeTypeEnum.getTitle())
                .noticeContent(String.format(noticeTypeEnum.getNoticeMsg(), projectDetail.getProjectName()))
                .bussinessId(appNoticeBoard.getBussinessId())
                .bussinessCode(projectDetail.getProjectCode())
                .build();
    }
}
