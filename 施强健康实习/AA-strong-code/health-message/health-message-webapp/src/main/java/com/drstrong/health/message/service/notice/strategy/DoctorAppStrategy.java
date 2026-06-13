package com.drstrong.health.message.service.notice.strategy;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.message.enums.MsgKindEnum;
import com.drstrong.health.message.enums.TerminalCodeEnum;
import com.drstrong.health.message.fegin.ICmsFeignClient;
import com.drstrong.health.message.model.request.*;
import com.drstrong.health.message.model.response.middleground.OrgAndUserInfoResponse;
import com.drstrong.health.message.model.response.middleground.OrgAndUserResponse;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.message.service.notice.INoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/3
 */
@Slf4j
@Service
public class DoctorAppStrategy extends AppStrategy {

    @Autowired
    private INoticeService noticeService;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Override
    public TerminalCodeEnum getAppTypeEnum() {
        return TerminalCodeEnum.DOCTOR;
    }

    @Override
    public String msgAdd(NoticeAddRequest noticeAddRequest) {
        //医生端消息推送
        NoticePushMqRequest noticePushMqRequest = buildPushNotice(noticeAddRequest);
        return noticeService.doctorNoticeSend(noticePushMqRequest).toString();
    }

    @Override
    public void msgDel(NoticeDelRequest noticeDelRequest) {
        throw new BusinessException("暂不支持医生端消息删除");
    }

    @Override
    public OrgAndUserResponse userAndOrgAndCount(Integer orgId) {
        return cmsFeignClient.userAndOrgAndCount(orgId);
    }

    @Override
    public OrgAndUserInfoResponse queryOrgUserInfo(QueryOrgUserRequest queryOrgUserRequest) {
        if (StrUtil.isEmpty(queryOrgUserRequest.getName())) {
            throw new BusinessException("请输入搜索内容");
        }
        return cmsFeignClient.queryOrgUserInfo(queryOrgUserRequest);
    }

    @Override
    public List<Long> listUserIdsByOrgSonIds(QueryOrgInfoRequest queryOrgInfoRequest) {
        if (CollectionUtil.isEmpty(queryOrgInfoRequest.getOrgIds())) {
            throw new BusinessException("标签ids不能为空");
        }
        return cmsFeignClient.listUserIdsByOrgSonIds(queryOrgInfoRequest);
    }

    @Override
    public List<OrgResponse> orgListByIds(QueryOrgInfoRequest queryOrgInfoRequest) {
        if (CollectionUtil.isEmpty(queryOrgInfoRequest.getOrgIds())) {
            throw new BusinessException("标签ids不能为空");
        }
        return cmsFeignClient.orgListByIds(queryOrgInfoRequest);
    }

    @Override
    public List<UserQueryResponse> userListByIds(QueryUserInfoRequest queryUserInfoRequest) {
        if (CollectionUtil.isEmpty(queryUserInfoRequest.getUserIds())) {
            throw new BusinessException("用户ids不能为空");
        }
        return cmsFeignClient.userListByIds(queryUserInfoRequest);
    }

    private NoticePushMqRequest buildPushNotice(NoticeAddRequest noticeAddRequest) {
        log.info("消息中心调用入参：{}", noticeAddRequest);
        NoticePushMqRequest noticePushMqRequest = new NoticePushMqRequest();
        Integer msgKind = noticeAddRequest.getMsgKind();
        if (msgKind.equals(MsgKindEnum.SYSTEM.getCode())) {
            //系统消息
            NoticeContent msgContent = noticeAddRequest.getMsgContent();
            noticePushMqRequest.setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_SYSTEM.getCode())
                    .setUcUserIdList(noticeAddRequest.getReceivers())
                    .setNoticeDetailTitle(msgContent.getContent())
                    .setNoticeDetailSource(NoticeTypeEnum.NOTICETYPE_SYSTEM.getSource())
                    .setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_SYSTEM.getCode())
                    .setBusinessId(noticeAddRequest.getMsgKey())
                    .setNoticeDetailSendTime(new Date());
            return noticePushMqRequest;
        } else if (msgKind.equals(MsgKindEnum.BANNER.getCode())) {
            //banner、弹框、运营活动
            return noticePushMqRequest;
        } else {
            log.info("没有该通知类型msgKind:{}", msgKind);
            throw new BusinessException("没有该通知类型");
        }
    }
}
