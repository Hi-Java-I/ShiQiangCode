package com.drstrong.health.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.AssistantNoticeMqMsg;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.entity.ImGroupNotice;
import com.drstrong.health.im.domain.mongo.GroupMember;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.mapper.ImGroupNoticeMapper;
import com.drstrong.health.im.mq.utils.MqMessageHandler;
import com.drstrong.health.im.service.IImGroupNoticeService;
import com.drstrong.health.im.service.IImGroupOperateRecordService;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.dto.GroupOperateRecordDTO;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;
import com.drstrong.health.third.party.remote.api.letao.LetaoMessageRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 群组通知 服务实现类
 * </p>
 *
 * @author lx
 * @since 2021-11-01
 */
@Slf4j
@Service
public class ImGroupNoticeServiceImpl extends ServiceImpl<ImGroupNoticeMapper, ImGroupNotice> implements IImGroupNoticeService {

    @Autowired
    IImGroupOperateRecordService iImGroupOperateRecordService;
    @Autowired
    private ImGroupMongoService imGroupMongoService;
    @Autowired
    IMessageService iMessageService;
    @Autowired
    MqMessageHandler mqMessageHandler;
    @Resource
    LetaoMessageRemoteApi letaoMessageRemoteApi;

    @Value(value = "${health.im.rocketmq.topic.sync-notice:topId_sync_notice}")
    private String syncNoticeTopic;


    @Value(value = "${health.im.delay-days.admin-no-handle-notice:7天后该申请自动失效}")
    private String noHandleNoticeDelayDays;

    @Override
    public CommonResponse<PageResult<GroupNoticeVO>> pageMyNotice(Integer current, Integer size, Integer userType, Long userId) {
        Page<ImGroupNotice> page = new Page<>(current, size);
        LambdaQueryWrapper<ImGroupNotice> queryWrapper = Wrappers.<ImGroupNotice>lambdaQuery()
                .eq(ImGroupNotice::getToUcId, userId)
                .eq(ImGroupNotice::getToType, userType)
                .orderByDesc(ImGroupNotice::getCreatedAt);
        Page<ImGroupNotice> noticePage = this.page(page, queryWrapper);
        List<ImGroupNotice> records = noticePage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new PageResult<>(new ArrayList<>(), (int) noticePage.getTotal(), current, size));
        }
        List<GroupNoticeVO> resultList = records.stream().map(groupNotice -> {
            GroupNoticeVO groupNoticeVO = new GroupNoticeVO();
            BeanUtils.copyProperties(groupNotice, groupNoticeVO);
            groupNoticeVO.setCreatedTime(groupNotice.getCreatedAt().getTime());
            groupNoticeVO.setOverTimeDesc(noHandleNoticeDelayDays);
            return groupNoticeVO;
        }).collect(Collectors.toList());
        return CommonResponse.success(new PageResult<>(resultList, (int) noticePage.getTotal(), size, current));
    }

    @Override
    public CommonResponse<List<GroupNoticeVO>> listMyNotice(Integer userType, Long userId) {
        LambdaQueryWrapper<ImGroupNotice> queryWrapper = Wrappers.<ImGroupNotice>lambdaQuery()
                .eq(ImGroupNotice::getToUcId, userId)
                .eq(ImGroupNotice::getToType, userType)
                .orderByDesc(ImGroupNotice::getCreatedAt);
        List<ImGroupNotice> records = this.list(queryWrapper);
        List<GroupNoticeVO> resultList = records.stream().map(groupNotice -> {
            GroupNoticeVO groupNoticeVO = new GroupNoticeVO();
            BeanUtils.copyProperties(groupNotice, groupNoticeVO);
            groupNoticeVO.setCreatedTime(groupNotice.getCreatedAt().getTime());
            return groupNoticeVO;
        }).collect(Collectors.toList());
        return CommonResponse.success(resultList);
    }

    @Override
    public CommonResponse<GroupNoticeVO> noticeDetail(Long noticeId){
        ImGroupNotice groupNotice = this.getById(noticeId);
        if (Objects.isNull(groupNotice)){
            log.error("获取通知为空id:{}" , noticeId);
            return CommonResponse.success();
        }
        GroupNoticeVO groupNoticeVO = new GroupNoticeVO();
        BeanUtils.copyProperties(groupNotice, groupNoticeVO);
        groupNoticeVO.setCreatedTime(groupNotice.getCreatedAt().getTime());
        return CommonResponse.success(groupNoticeVO);
    }


    @Override
    public CommonResponse<List<GroupNoticeVO>> noticeDetailByIds(List<Long> noticeIds){
        LambdaQueryWrapper<ImGroupNotice> queryWrapper = Wrappers.<ImGroupNotice>lambdaQuery()
                .in(ImGroupNotice::getId, noticeIds)
                .eq(ImGroupNotice::getDeleteFlag, false);
        List<ImGroupNotice> imGroupNoticeList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(imGroupNoticeList)){
            return CommonResponse.success();
        }
        List<GroupNoticeVO> groupNoticeVOList = BeanUtil.copyToList(imGroupNoticeList, GroupNoticeVO.class);
        return CommonResponse.success(groupNoticeVOList);
    }


    @Override
    public CommonResponse<List<GroupNoticeVO>> listMyUnreadNotice(Integer userType, Long userId) {
        LambdaQueryWrapper<ImGroupNotice> queryWrapper = Wrappers.<ImGroupNotice>lambdaQuery()
                .eq(ImGroupNotice::getToUcId, userId)
                .eq(ImGroupNotice::getToType, userType)
                .eq(ImGroupNotice::getReadFlag, Constant.READ_STATUS.UNREAD);
        List<ImGroupNotice> resultList = this.list(queryWrapper);
        List<GroupNoticeVO> collect = resultList.stream().map(groupNotice -> {
            GroupNoticeVO groupNoticeVO = new GroupNoticeVO();
            BeanUtils.copyProperties(groupNotice, groupNoticeVO);
            groupNoticeVO.setCreatedTime(groupNotice.getCreatedAt().getTime());
            return groupNoticeVO;
        }).collect(Collectors.toList());
        return CommonResponse.success(collect);
    }

    @Override
    public CommonResponse<Integer> countMyUnreadNotice(Integer userType, Long userId) {
        LambdaQueryWrapper<ImGroupNotice> queryWrapper = Wrappers.<ImGroupNotice>lambdaQuery()
                .eq(ImGroupNotice::getToUcId, userId)
                .eq(ImGroupNotice::getToType, userType)
                .eq(ImGroupNotice::getReadFlag, Constant.READ_STATUS.UNREAD);
        int count = this.count(queryWrapper);
        return CommonResponse.success(count);
    }


    @Override
    public void sendCmdMessageToEveryone(String groupId, GroupOperateRecordDTO dto, Integer action, String content){
        ImGroup group = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);

        List<GroupMember> groupMembers = group.getGroupMembers();
        groupMembers.add(group.getOwnerInfo());

        // 扩展内容中添加群组id信息，医助flutter客户端用来移除会话
        Map<String, Object> extensionMap = new HashMap<>(1);
        extensionMap.put("groupId", groupId);

        Map<String, Object> cmdMap = new HashMap<>(1);
        cmdMap.put("content", content);
        log.info("群成员批量发送透传消息groupId:{},groupMembers.size={}, content：{}", groupId, groupMembers.size(), content);

        // 所有群成员发送透传消息   先groupMembers根据identityType 分组  分别去发
        Map<Integer, List<GroupMember>> groupMemberMap = groupMembers.stream().collect(Collectors.groupingBy(GroupMember::getIdentityType));
        groupMemberMap.forEach((identityType, groupMembersList) -> doSendCmdToGroupMembers(dto, action, identityType, groupMembersList, cmdMap, extensionMap));
    }

    private void doSendCmdToGroupMembers(GroupOperateRecordDTO dto, Integer action, Integer identityType, List<GroupMember> groupMembersList,
                                         Map<String, Object> cmdMap, Map<String, Object> extensionMap) {
        try {
            // groupMembersList 中for循环取出 userId, 逗号拼接
            String userIds = groupMembersList.stream().map(GroupMember::getUserId).map(String::valueOf).collect(Collectors.joining(StrUtil.COMMA));

            UserTypeEnum createType = UserTypeEnum.getByValue(dto.getCreatedUserType());
            UserTypeEnum targetType = UserTypeEnum.getByValue(identityType);

            CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
            cmdMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
            cmdMessageDTO.setAction(action);
            cmdMessageDTO.setFrom(String.valueOf(dto.getCreatedBy()));
            cmdMessageDTO.setFromType(createType);
            cmdMessageDTO.setTo(userIds);
            cmdMessageDTO.setToType(targetType);
            cmdMessageDTO.setData(cmdMap);
            cmdMessageDTO.setExtension(extensionMap);
            iMessageService.sendCmdMessages(cmdMessageDTO);
        } catch (Exception e) {
            log.error("批量发送透传消息给群成员失败 identityType:{},groupMembers.size={}, content：{}", identityType, groupMembersList.size(), cmdMap, e);
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateNoticeForEveryoneWhenDismiss(GroupOperateRecordDTO dto, Long operateRecordId) {
        Ensure.that(operateRecordId).isNotNull().orThrowBusinessException("操作记录id不能为空");
        String groupId = dto.getGroupId();

        //使该群的【待处理】通知失效
        LambdaUpdateWrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TIMEOUT)
                .eq(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TO_BE_HANDLED)
                .eq(ImGroupNotice::getGroupId, groupId);
       this.update(updateWrapper);

        ImGroup group = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);
        List<GroupMember> groupMembers = group.getGroupMembers();
        if (!CollectionUtils.isEmpty(groupMembers)) {
            List<GroupMember> notDeleteGroupMembers = groupMembers.stream()
                    .filter(groupMember -> !groupMember.getDeleteFlag())
                    .collect(Collectors.toList());
            String content = String.format(Constant.GROUP_NOTICE_CONTENT.DISMISS_GROUP, dto.getCreatedUsername());
            List<ImGroupNotice> groupNotices = new ArrayList<>();
            for (GroupMember groupMember : notDeleteGroupMembers) {
                ImGroupNotice groupNotice = new ImGroupNotice();
                groupNotice.setOperateRecordId(operateRecordId);
                groupNotice.setGroupId(groupId);
                groupNotice.setEventType(Constant.GROUP_EVENT_TYPE.DISMISS);
                groupNotice.setSource(Constant.GroupNoticeSource.ADMIN_OR_OWNER);

                groupNotice.setFromId(dto.getCreatedUserId());
                groupNotice.setFromUcId(dto.getCreatedBy());
                groupNotice.setFromType(dto.getCreatedUserType());
                groupNotice.setFromName(dto.getCreatedUsername());
                groupNotice.setFromHeadUrl(dto.getNoticeHeadUrl());

                groupNotice.setToId(groupMember.getOldUserId());
                groupNotice.setToUcId(groupMember.getUserId());
                groupNotice.setToType(groupMember.getIdentityType());
                groupNotice.setToName(groupMember.getUsername());

                groupNotice.setCreatedBy(dto.getCreatedBy());
                groupNotice.setChangedBy(dto.getCreatedBy());

                groupNotice.setContent(content);

                //发送人是BD时处理文案
                if (UserTypeEnum.isAssistant(groupNotice.getToType())) {
                    groupNotice.setContent(String.format(Constant.GROUP_NOTICE_CONTENT.BD_DISMISS_GROUP, group.getGroupName()));
                }
                groupNotices.add(groupNotice);
            }
            boolean save = this.saveBatch(groupNotices);
            for (ImGroupNotice notice : groupNotices) {
                //医生团队三期 公告发送给BD时，同步公告
                if (UserTypeEnum.isAssistant(notice.getToType())){
                    AssistantNoticeMqMsg build = AssistantNoticeMqMsg.builder()
                            .businessId(notice.getId())
                            .ucUserId(notice.getToUcId())
                            .noticeInfoTitle("团队通知")
                            .noticeInfoContent(notice.getContent())
                            .noticeInfoSource("医生团队")
                            .noticeInfoSendTime(notice.getCreatedAt())
                            .noticeInfoClientType(AccountTypeEnum.ASSISTANT.getValue())
                            .noticeTypeId(8)
                            .noticeStatus(notice.getNoticeStatus())
                            .isRead(notice.getReadFlag())
                            .fromUcUserId(notice.getFromUcId())
                            .build();
                    mqMessageHandler.sendMsg(syncNoticeTopic, null, build);
                }
            }
            if (save) {
                Map<String, Object> cmdMap = new HashMap<>(1);
                cmdMap.put("content", content);
                cmdMap.put("teamId", dto.getTeamId());
                // 扩展内容中添加群组id信息，医助flutter客户端用来移除会话
                Map<String, Object> extensionMap = new HashMap<>(1);
                extensionMap.put("groupId", groupId);
                log.info("generateNoticeForEveryoneWhenDismiss:开始给所有群成员发送解散群消息，成员个数：{},消息内容：{}", notDeleteGroupMembers.size(), content);

                // 保存成功后，为所有群成员发送透传消息  先groupMembers根据identityType 分组  分别批量去发
                Map<Integer, List<GroupMember>> groupMemberMap = notDeleteGroupMembers.stream().collect(Collectors.groupingBy(GroupMember::getIdentityType));
                groupMemberMap.forEach((identityType, groupMembersList) -> {
                    try {
                        // groupMembersList 中for循环取出 userId, 逗号拼接
                        String userIds = groupMembersList.stream().map(GroupMember::getUserId).map(String::valueOf).collect(Collectors.joining(StrUtil.COMMA));
                        UserTypeEnum createType = UserTypeEnum.getByValue(dto.getCreatedUserType());
                        UserTypeEnum targetType = UserTypeEnum.getByValue(identityType);

                        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
                        cmdMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
                        cmdMessageDTO.setAction(MsgTypeEnum.CMD_DISMISS_GROUP.getBusinessType());
                        cmdMessageDTO.setFrom(String.valueOf(dto.getCreatedBy()));
                        cmdMessageDTO.setFromType(createType);
                        cmdMessageDTO.setTo(userIds);
                        cmdMessageDTO.setToType(targetType);
                        cmdMessageDTO.setData(cmdMap);
                        cmdMessageDTO.setExtension(extensionMap);
                        iMessageService.sendCmdMessages(cmdMessageDTO);
                    } catch (Exception e) {
                        log.error("批量发送透传消息给群成员失败 identityType:{},groupMembers.size={}, content：{}", identityType, groupMembersList.size(), cmdMap, e);
                    }
                });

            }else{
                log.error("dismissGroup:批量保存通知失败，不再为所有群成员发送透传消息");
            }

        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateNoticeForEveryoneWhenSetAdmin(GroupOperateRecordDTO dto, Long operateRecordId, String content) {
        Ensure.that(operateRecordId).isNotNull().orThrowBusinessException("操作记录id不能为空");
        String groupId = dto.getGroupId();
        ImGroup group = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);
        List<GroupMember> groupMembers = group.getGroupMembers();
        if (!CollectionUtils.isEmpty(groupMembers)) {
            List<GroupMember> notDeleteGroupMembers = groupMembers.stream()
                    .filter(groupMember -> false == groupMember.getDeleteFlag())
                    .filter(groupMember -> Objects.equals(dto.getTargetUcUserId(), groupMember.getUserId()))
                    //需求变更，改为仅给群主、本人发送
                    .collect(Collectors.toList());
            notDeleteGroupMembers.add(group.getOwnerInfo());
            List<ImGroupNotice> groupNotices = new ArrayList<>();
            for (GroupMember groupMember : notDeleteGroupMembers) {
                ImGroupNotice groupNotice = new ImGroupNotice();
                groupNotice.setOperateRecordId(operateRecordId);
                groupNotice.setGroupId(groupId);
                groupNotice.setEventType(dto.getEventType());
                groupNotice.setSource(Constant.GroupNoticeSource.ADMIN_OR_OWNER);

                groupNotice.setFromId(dto.getCreatedUserId());
                groupNotice.setFromUcId(dto.getCreatedBy());
                groupNotice.setFromType(dto.getCreatedUserType());
                groupNotice.setFromName(dto.getCreatedUsername());
                groupNotice.setFromHeadUrl(dto.getNoticeHeadUrl());

                groupNotice.setToId(groupMember.getOldUserId());
                groupNotice.setToUcId(groupMember.getUserId());
                groupNotice.setToType(groupMember.getIdentityType());
                groupNotice.setToName(groupMember.getUsername());

                groupNotice.setCreatedBy(dto.getCreatedBy());
                groupNotice.setChangedBy(dto.getCreatedBy());

                groupNotice.setContent(content);
                //管理员处理
                if (Objects.equals(dto.getTargetUcUserId(), groupMember.getUserId())){
                    if (Objects.equals(dto.getEventType(), Constant.GROUP_EVENT_TYPE.ADD_ADMIN)){
                        groupNotice.setContent(Constant.GROUP_NOTICE_CONTENT.SET_ADMIN);
                    }else {
                        groupNotice.setContent(Constant.GROUP_NOTICE_CONTENT.CANCLE_ADMIN);
                    }
                }
                groupNotices.add(groupNotice);
            }
            this.saveBatch(groupNotices);
            for (ImGroupNotice notice : groupNotices) {
                //医生团队三期 公告发送给BD时，同步公告
                if (UserTypeEnum.isAssistant(notice.getToType())) {
                    AssistantNoticeMqMsg build = AssistantNoticeMqMsg.builder()
                            .businessId(notice.getId())
                            .ucUserId(notice.getToUcId())
                            .noticeInfoTitle("团队通知")
                            .noticeInfoContent(notice.getContent())
                            .noticeInfoSource("医生团队")
                            .noticeInfoSendTime(notice.getCreatedAt())
                            .noticeInfoClientType(AccountTypeEnum.ASSISTANT.getValue())
                            .noticeTypeId(8)
                            .noticeStatus(notice.getNoticeStatus())
                            .isRead(notice.getReadFlag())
                            .fromUcUserId(notice.getFromUcId())
                            .build();
                    mqMessageHandler.sendMsg(syncNoticeTopic, null, build);
                }
            }
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateNoticeWhenHandleApply(ImGroupNotice groupNotice, Long operateRecordId, Integer result, String noticeHeadUrl) {
        Ensure.that(operateRecordId).isNotNull().orThrowBusinessException("操作记录id不能为空");
        String resultStr = "";
        Integer eventType = 0;
        String content = "";
        //获取团队信息
        ImGroup group = imGroupMongoService.getGroupByGroupId(groupNotice.getGroupId());
        GroupMember ownerInfo = group.getOwnerInfo();
        if (Constant.GROUP_NOTICE_STATUS.AGREED.equals(result)) {
            resultStr = Constant.GROUP_NOTICE_CONTENT.AGREED;
            eventType = Constant.GROUP_EVENT_TYPE.AGREE;
            content = String.format(resultStr, ownerInfo.getUsername());

            //发送人是BD时处理文案
            if (UserTypeEnum.isAssistant(groupNotice.getFromType())) {
                resultStr = Constant.GROUP_NOTICE_CONTENT.BD_AGREED;
                //获取团队名称
                content = String.format(resultStr, group.getGroupName());
            }
        }else {
            resultStr = Constant.GROUP_NOTICE_CONTENT.REFUSE;
            eventType = Constant.GROUP_EVENT_TYPE.REFUSE;
            content = String.format(resultStr, ownerInfo.getUsername());
            //发送人是BD时处理文案
            if (UserTypeEnum.isAssistant(groupNotice.getFromType())) {
                resultStr = Constant.GROUP_NOTICE_CONTENT.BD_REFUSE;
                content = String.format(resultStr, group.getGroupName());
            }
        }

        ImGroupNotice newGroupNotice = new ImGroupNotice();
        newGroupNotice.setOperateRecordId(operateRecordId);
        newGroupNotice.setGroupId(groupNotice.getGroupId());
        groupNotice.setEventType(eventType);
        newGroupNotice.setSource(Constant.GroupNoticeSource.ADMIN_OR_OWNER);

        newGroupNotice.setFromId(groupNotice.getToId());
        newGroupNotice.setFromUcId(groupNotice.getToUcId());
        newGroupNotice.setFromType(groupNotice.getToType());
        newGroupNotice.setFromName(groupNotice.getToName());
        newGroupNotice.setFromHeadUrl(noticeHeadUrl);

        newGroupNotice.setToId(groupNotice.getFromId());
        newGroupNotice.setToUcId(groupNotice.getFromUcId());
        newGroupNotice.setToType(groupNotice.getFromType());
        newGroupNotice.setToName(groupNotice.getFromName());

        newGroupNotice.setContent(content);
        newGroupNotice.setCreatedBy(groupNotice.getToUcId());
        newGroupNotice.setChangedBy(groupNotice.getToUcId());
        this.save(newGroupNotice);
        //医生团队三期 公告发送给BD时，同步公告
        if (UserTypeEnum.isAssistant(newGroupNotice.getToType())){
            AssistantNoticeMqMsg build = AssistantNoticeMqMsg.builder()
                    .businessId(newGroupNotice.getId())
                    .ucUserId(newGroupNotice.getToUcId())
                    .noticeInfoTitle("团队通知")
                    .noticeInfoContent(newGroupNotice.getContent())
                    .noticeInfoSource("医生团队")
                    .noticeInfoSendTime(newGroupNotice.getCreatedAt())
                    .noticeInfoClientType(AccountTypeEnum.ASSISTANT.getValue())
                    .noticeTypeId(8)
                    .noticeStatus(newGroupNotice.getNoticeStatus())
                    .isRead(newGroupNotice.getReadFlag())
                    .fromUcUserId(newGroupNotice.getFromUcId())
                    .build();
            mqMessageHandler.sendMsg(syncNoticeTopic, null, build);
        }
        return;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateNoticeToAdminAndOwnerWhenRemoveMember(GroupOperateRecordDTO dto, Long operateRecordId, String content, String targetUsername) {
        Ensure.that(operateRecordId).isNotNull().orThrowBusinessException("操作记录id不能为空");
        String groupId = dto.getGroupId();
        ImGroup group = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);
        List<GroupMember> groupMembers = group.getGroupMembers();
        if (!CollectionUtils.isEmpty(groupMembers)) {
            List<GroupMember> notDeleteGroupMembers = groupMembers.stream()
                    .filter(groupMember -> Constant.GROUP_ROLE.ADMIN == groupMember.getGroupRole())
                    .filter(groupMember -> false == groupMember.getDeleteFlag())
                    .collect(Collectors.toList());
            notDeleteGroupMembers.add(group.getOwnerInfo());
            List<ImGroupNotice> groupNotices = new ArrayList<>();
            for (GroupMember groupMember : notDeleteGroupMembers) {
                //不给操作人发
                if(Objects.equals(dto.getCreatedBy(), groupMember.getUserId())){
                    continue;
                }
                ImGroupNotice groupNotice = new ImGroupNotice();
                groupNotice.setOperateRecordId(operateRecordId);
                groupNotice.setGroupId(groupId);
                groupNotice.setEventType(dto.getEventType());
                groupNotice.setSource(Constant.GroupNoticeSource.ADMIN_OR_OWNER);

                groupNotice.setFromId(dto.getCreatedUserId());
                groupNotice.setFromUcId(dto.getCreatedBy());
                groupNotice.setFromType(dto.getCreatedUserType());
                groupNotice.setFromName(dto.getCreatedUsername());
                groupNotice.setFromHeadUrl(dto.getMemberHeadUrl());

                groupNotice.setToId(groupMember.getOldUserId());
                groupNotice.setToUcId(groupMember.getUserId());
                groupNotice.setToType(groupMember.getIdentityType());
                groupNotice.setToName(groupMember.getUsername());

                groupNotice.setCreatedBy(dto.getCreatedBy());
                groupNotice.setChangedBy(dto.getCreatedBy());

                groupNotice.setContent(content);

                //BD文案处理
                if (UserTypeEnum.isAssistant(groupNotice.getToType())) {
                    String format = Constant.GROUP_NOTICE_CONTENT.BD_BE_REMOVE;
                    groupNotice.setContent(String.format(format, targetUsername, groupNotice.getFromName(), group.getGroupName()));
                }
                groupNotices.add(groupNotice);
            }
            this.saveBatch(groupNotices);
            for (ImGroupNotice notice : groupNotices) {
                //医生团队三期 公告发送给BD时，同步公告
                if (UserTypeEnum.isAssistant(notice.getToType())) {
                    AssistantNoticeMqMsg build = AssistantNoticeMqMsg.builder()
                            .businessId(notice.getId())
                            .ucUserId(notice.getToUcId())
                            .noticeInfoTitle("团队通知")
                            .noticeInfoContent(notice.getContent())
                            .noticeInfoSource("医生团队")
                            .noticeInfoSendTime(notice.getCreatedAt())
                            .noticeInfoClientType(AccountTypeEnum.ASSISTANT.getValue())
                            .noticeTypeId(8)
                            .noticeStatus(notice.getNoticeStatus())
                            .isRead(notice.getReadFlag())
                            .fromUcUserId(notice.getFromUcId())
                            .build();
                    mqMessageHandler.sendMsg(syncNoticeTopic, null, build);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void  generateNotice(GroupOperateRecordDTO dto, Long operateRecordId, String content) {

        Ensure.that(operateRecordId).isNotNull().orThrowBusinessException("操作记录id不能为空");

        ImGroupNotice groupNotice = new ImGroupNotice();

        groupNotice.setOperateRecordId(operateRecordId);
        groupNotice.setGroupId(dto.getGroupId());
        groupNotice.setEventType(dto.getEventType());
        if (Constant.GROUP_EVENT_TYPE.REMOVE_MEMBER.equals(dto.getEventType())){
            groupNotice.setSource(Constant.GroupNoticeSource.ADMIN_OR_OWNER);
        }


        if(Constant.GROUP_EVENT_TYPE.ADD_ADMIN.equals(dto.getEventType())
         || Constant.GROUP_EVENT_TYPE.CANCEL_ADMIN.equals(dto.getEventType())){
            groupNotice.setSource(Constant.GroupNoticeSource.ADMIN_OR_OWNER);
        }


        groupNotice.setFromId(dto.getCreatedUserId());
        groupNotice.setFromUcId(dto.getCreatedBy());
        groupNotice.setFromType(dto.getCreatedUserType());
        groupNotice.setFromName(dto.getCreatedUsername());
        groupNotice.setFromHeadUrl(dto.getNoticeHeadUrl());

        groupNotice.setToId(dto.getTargetUserId());
        groupNotice.setToUcId(dto.getTargetUcUserId());
        groupNotice.setToType(dto.getTargetUserType());
        groupNotice.setToName(dto.getTargetUsername());

        groupNotice.setCreatedBy(dto.getCreatedBy());
        groupNotice.setChangedBy(dto.getCreatedBy());


        ImGroup group = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupNotice.getGroupId());

        //移除成员，且被移除人是BD时
        if (Constant.GROUP_EVENT_TYPE.REMOVE_MEMBER.equals(dto.getEventType()) && UserTypeEnum.isAssistant(groupNotice.getToType())){
            content = String.format(Constant.GROUP_NOTICE_CONTENT.BD_MEMBER_BE_EXITED, dto.getCreatedUsername(), group.getGroupName());
        }


        //成员退群，且管理员是BD时
        if (Constant.GROUP_EVENT_TYPE.EXIT_GROUP.equals(dto.getEventType()) && UserTypeEnum.isAssistant(groupNotice.getToType())){
            String format =UserTypeEnum.isDoctor(groupNotice.getFromType()) ?  Constant.GROUP_NOTICE_CONTENT.BD_DOCTOR_MEMBER_EXIT : Constant.GROUP_NOTICE_CONTENT.BD_ASSISTANT_MEMBER_EXIT;
            content = String.format(format, dto.getCreatedUsername(), group.getGroupName());
        }

        //申请入群，管理员是BD时
        if (Constant.GROUP_EVENT_TYPE.APPLY.equals(dto.getEventType()) && UserTypeEnum.isAssistant(groupNotice.getToType())){
            String format =UserTypeEnum.isDoctor(groupNotice.getFromType()) ?  Constant.GROUP_NOTICE_CONTENT.BD_DOCTOR_APPLY : Constant.GROUP_NOTICE_CONTENT.BD_ASSISTANT_APPLY;
            content = String.format(format, dto.getCreatedUsername(), group.getGroupName());
        }

        groupNotice.setContent(content);

        if (Constant.GROUP_EVENT_TYPE.APPLY.equals(dto.getEventType())){
            groupNotice.setNoticeStatus(Constant.GROUP_NOTICE_STATUS.TO_BE_HANDLED);
        }
        this.save(groupNotice);
        //医生团队三期 公告发送给BD时，同步公告
        if (UserTypeEnum.isAssistant(groupNotice.getToType())){
            AssistantNoticeMqMsg build = AssistantNoticeMqMsg.builder()
                    .businessId(groupNotice.getId())
                    .ucUserId(groupNotice.getToUcId())
                    .noticeInfoTitle("团队通知")
                    .noticeInfoContent(groupNotice.getContent())
                    .noticeInfoSource("医生团队")
                    .noticeInfoSendTime(groupNotice.getCreatedAt())
                    .noticeInfoClientType(AccountTypeEnum.ASSISTANT.getValue())
                    .noticeTypeId(8)
                    .noticeStatus(groupNotice.getNoticeStatus())
                    .isRead(groupNotice.getReadFlag())
                    .fromUcUserId(groupNotice.getFromUcId())
                    .build();
            mqMessageHandler.sendMsg(syncNoticeTopic, null, build);
        }
        return;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> makeNoticeReadByIds(List<Long> noticeIds) {
        if (CollectionUtils.isEmpty(noticeIds)) {
            return CommonResponse.fail("通知ids不能为空");
        }
        LambdaUpdateWrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getReadFlag, Constant.READ_STATUS.READ)
                .in(ImGroupNotice::getId, noticeIds);
        this.update(updateWrapper);
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> makeNoticeReadByUcUserId(Integer userType, Long userUcId) {
        LambdaUpdateWrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getReadFlag, Constant.READ_STATUS.READ)
                .eq(ImGroupNotice::getToUcId,userUcId)
                .eq(ImGroupNotice::getToType,userType);
        this.update(updateWrapper);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<List<String>> getAppliedGroupIds(Long userId, Integer identityType) {
        List<String> response = new ArrayList<>();
        List<ImGroupNotice> records = this.list(Wrappers.<ImGroupNotice>lambdaQuery()
                .eq(ImGroupNotice::getFromUcId, userId)
                .eq(ImGroupNotice::getFromType, identityType)
                .eq(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TO_BE_HANDLED)
                .select(ImGroupNotice::getId, ImGroupNotice::getGroupId));
        if (!CollectionUtils.isEmpty(records)) {
            Set<String> set = records.stream().map(ImGroupNotice::getGroupId).collect(Collectors.toSet());
            response.addAll(set);
        }
        return CommonResponse.success(response);
    }

    @Override
    public CommonResponse<Void> makeNoticeInvalid(Long noticeId) {
        LambdaUpdateWrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TIMEOUT)
                .eq(ImGroupNotice::getId, noticeId);
        this.update(updateWrapper);
        return CommonResponse.success();
    }

    @Override
    public boolean makeNoticeInvalidByGroupId(String groupId) {
        Ensure.that(groupId).isNotNull().orThrowBusinessException("groupId不能为空");
        LambdaUpdateWrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TIMEOUT)
                .eq(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TO_BE_HANDLED)
                .eq(ImGroupNotice::getGroupId, groupId);
        return this.update(updateWrapper);
    }


    @Override
    public CommonResponse<Void> updateNoticeStatus(Long noticeId, Integer status){
        Wrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getNoticeStatus, status)
                .eq(ImGroupNotice::getId, noticeId);
        this.update(updateWrapper);
        return CommonResponse.success();
    }

}
