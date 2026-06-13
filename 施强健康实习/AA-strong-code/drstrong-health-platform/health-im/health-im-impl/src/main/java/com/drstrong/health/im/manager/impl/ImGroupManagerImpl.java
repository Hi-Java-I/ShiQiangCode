package com.drstrong.health.im.manager.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.manager.ImGroupManager;
import com.drstrong.health.imapi.domain.dto.CreateGroupDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.vo.CreateGroupVO;
import com.easemob.im.server.EMException;
import com.easemob.im.server.EMService;
import com.easemob.im.server.model.EMBlock;
import com.easemob.im.server.model.EMGroup;
import com.easemob.im.shaded.reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ImGroupManagerImpl implements ImGroupManager {

    @Autowired
    private EMService emService;

    @Override
    public CommonResponse<CreateGroupVO> initCreatePublicGroup(CreateGroupDTO group) {
        long begin = System.currentTimeMillis();
        List<String> members = getMembers(group);
        CommonResponse<CreateGroupVO> vo = CommonResponse.success();
        emService.group()
                .createPublicGroup(String.valueOf(group.getOwner()), group.getGroupName(), group.getDescription(),
                        members, group.getMaxMembers(), group.getNeedApproveToJoin())
                .doOnSuccess(groupId -> {
                    log.info("创建群聊成功，param={}, cost:{}ms", group, (System.currentTimeMillis() - begin));
                    vo.setData(new CreateGroupVO(groupId));
                })
                .doOnError(err -> {
                    log.error("创建群聊失败, param = {}, error:{}, cost: {}ms"
                            , group, err.getMessage(), (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    private List<String> getMembers(CreateGroupDTO group) {
        log.info("group{}", group);
        List<String> members = new ArrayList<>();
        if (CollUtil.isNotEmpty(group.getGroupMembers())) {
            for (GroupMemberDTO member : group.getGroupMembers()) {
                UserTypeEnum type = UserTypeEnum.getByValue(member.getIdentityType());
                String emUserId = UserUtil.getEmUserId(member.getUserId(), type);
                members.add(emUserId);
            }
        }
        return members;
    }

    @Override
    public CommonResponse<CreateGroupVO> createPublicGroup(CreateGroupDTO group) {
        List<String> members = getMembers(group);
        UserTypeEnum type = UserTypeEnum.getByValue(group.getOwnerInfo().getIdentityType());
        String owner = UserUtil.getEmUserId(group.getOwner(), type);
        CommonResponse<CreateGroupVO> vo = CommonResponse.success();
        long begin = System.currentTimeMillis();
        emService.group()
                .createPublicGroup(owner, group.getGroupName(), group.getDescription(),
                        members, group.getMaxMembers(), group.getNeedApproveToJoin())
                .doOnSuccess(groupId -> {
                    log.info("创建群聊成功，耗时:{}ms, groupId = {}", (System.currentTimeMillis() - begin), groupId);
                    vo.setData(new CreateGroupVO(groupId, String.valueOf(group.getOwner()), null));
                })
                .doOnError(err -> {
                    log.error("创建群聊失败，耗时:{}ms, error = {}, param = {}"
                            , (System.currentTimeMillis() - begin), err.toString(), group);
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse<CreateGroupVO> createPrivateGroup(CreateGroupDTO group) {
        long begin = System.currentTimeMillis();
        CommonResponse<CreateGroupVO> vo = CommonResponse.success();
        emService.group()
                .createPrivateGroup(String.valueOf(group.getOwner()), group.getGroupName(), group.getDescription(),
                        !CollectionUtils.isEmpty(group.getGroupMembers()) ? group.getGroupMembers().stream()
                                .map(i -> String.valueOf(i.getUserId())).collect(Collectors.toList()) : null,
                        group.getMaxMembers(), group.getNeedApproveToJoin())
                .doOnSuccess(groupId -> {
                    log.info("createPrivateGroup success, groupId = {}, cost:{}ms"
                            , groupId, (System.currentTimeMillis() - begin));
                    vo.setData(new CreateGroupVO(groupId));
                })
                .doOnError(err -> {
                    log.error("createPrivateGroup fail, error = {}, param = {}, cost:{}ms"
                            , err.toString(), group, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse addGroupMember(String groupId, String userId, UserTypeEnum type) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.group()
                .addGroupMember(groupId, emUserId)
                .doOnSuccess(ig -> {
                    log.info("addGroupMember success, groupId={}, emUserId={}, cost:{}ms", groupId, emUserId, (System.currentTimeMillis() - begin));
                })
                .doOnError(err -> {
                    log.error("addGroupMember fail, groupId={}, emUserId={}, error = {}, cost:{}ms"
                            , groupId, emUserId, err.toString(), (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse removeGroupMember(String groupId, String userId, UserTypeEnum type) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.group()
                .removeGroupMember(groupId, emUserId)
                .doOnSuccess(resp -> {
                    log.info("removeGroupMember success, groupId={}, emUserId={}, cost:{}ms", groupId, emUserId, (System.currentTimeMillis() - begin));
                })
                .doOnError(err -> {
                    log.error("removeGroupMember fail, error = {}, groupId={}, emUserId={}, cost:{}ms"
                            , err.toString(), groupId, emUserId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse addGroupAdmin(String groupId, String userId, UserTypeEnum type) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.group()
                .addGroupAdmin(groupId, emUserId)
                .doOnSuccess(ig -> log.info("addGroupAdmin success, groupId={}, emUserId={}, cost:{}ms"
                        , groupId, emUserId, (System.currentTimeMillis() - begin)))
                .doOnError(err -> {
                    log.error("addGroupAdmin fail, groupId={}, emUserId={}, error = {}, cost:{}ms"
                            , groupId, emUserId, err.toString(), (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse removeGroupAdmin(String groupId, String userId, UserTypeEnum type) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.group()
                .removeGroupAdmin(groupId, emUserId)
                .doOnSuccess(resp -> log.info("removeGroupAdmin success, groupId={}, emUserId={}, cost:{}ms"
                        , groupId, emUserId, (System.currentTimeMillis() - begin)))
                .doOnError(err -> {
                    log.error("removeGroupAdmin fail, error = {}, groupId={}, emUserId={}, cost:{}ms"
                            , err.toString(), groupId, emUserId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse<List<String>> listAllGroupMembers(String groupId) {
        long begin = System.currentTimeMillis();
        List<String> list = new ArrayList<>();
        CommonResponse<List<String>> vo = CommonResponse.success(list);
        emService.group()
                .listAllGroupMembers(groupId)
                .doOnNext(list::add)
                .doOnError(err -> {
                    log.error("listAllGroupMembers fail, error = {}, groupId={}, cost:{}ms"
                            , err.toString(), groupId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .blockLast();
        log.info("listAllGroupMembers end, groupId={}, cost:{}ms", groupId, (System.currentTimeMillis() - begin));
        return vo;
    }

    @Override
    public CommonResponse<List<String>> listGroupsUserJoined(String userId, UserTypeEnum type) {
        long begin = System.currentTimeMillis();
        String emUserId = UserUtil.getEmUserId(userId, type);
        List<String> list = new ArrayList<>();
        CommonResponse<List<String>> vo = CommonResponse.success(list);
        emService.group()
                .listGroupsUserJoined(emUserId)
                .doOnNext(list::add)
                .doOnError(err -> {
                    log.error("listGroupsUserJoined fail, emUserId={}, cost:{}ms, error = {}"
                            , emUserId, (System.currentTimeMillis() - begin), err.toString());
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .blockLast();
        log.info("listGroupsUserJoined end, userId={},type={},cost:{}ms", userId, type, (System.currentTimeMillis() - begin));
        return vo;
    }

    @Override
    public CommonResponse<EMGroup> getGroupDetail(String groupId) {
        long begin = System.currentTimeMillis();
        CommonResponse<EMGroup> vo = CommonResponse.success();
        EMGroup emGroup = emService.group()
                .getGroup(groupId)
                .doOnError(err -> {
                    log.error("getGroupDetail fail, groupId={}, cost:{}ms, error = {}"
                            , groupId, (System.currentTimeMillis() - begin), err.toString());
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        vo.setData(emGroup);
        log.info("getGroupDetail end, groupId={}, cost:{}ms", groupId, (System.currentTimeMillis() - begin));
        return vo;
    }

    @Override
    public CommonResponse initDestroyGroup(String groupId) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        emService.group()
                .destroyGroup(groupId)
                .doOnSuccess(resp -> {
                })
                .doOnError(err -> {
                    log.error("注销群失败, groupId={}, cost:{}ms, error:"
                            , groupId, (System.currentTimeMillis() - begin), err);
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse destroyGroup(String groupId) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        emService.group()
                .destroyGroup(groupId)
                .doOnSuccess(resp -> {
                    log.info("destroyGroup success, groupId={}, cost:{}ms", groupId, (System.currentTimeMillis() - begin));
                })
                .doOnError(err -> {
                    log.error("destroyGroup fail, groupId={}, error = {}, cost:{}ms"
                            , groupId, err.toString(), (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse getUsersBlockedSendMsgToGroup(String groupId) {
        long begin = System.currentTimeMillis();
        List<EMBlock> list = new ArrayList<>();
        CommonResponse vo = CommonResponse.success();
        emService.block()
                .getUsersBlockedSendMsgToGroup(groupId)
                .doOnNext(list::add)
                .doOnError(err -> {
                    log.error("getUsersBlockedSendMsgToGroup fail, error = {}, groupId={}, cost:{}ms"
                            , err.toString(), groupId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .blockLast();
        vo.setData(list);
        log.info("getUsersBlockedSendMsgToGroup end, groupId={}, cost:{}ms", groupId, (System.currentTimeMillis() - begin));
        return vo;
    }

    @Override
    public CommonResponse initBlockUserSendMsgToGroup(String userId, UserTypeEnum type, String groupId, Duration duration) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.block()
                .blockUserSendMsgToGroup(emUserId, groupId, duration)
                .doOnSuccess(resp -> {
                })
                .doOnError(err -> {
                    log.error("禁言失败, error = {}, emUserId={}, groupId={}, duration= {}, cost:{}ms"
                            , err.toString(), emUserId, groupId, duration, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse blockUserSendMsgToGroup(String userId, UserTypeEnum type, String groupId, Duration duration) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.block()
                .blockUserSendMsgToGroup(emUserId, groupId, duration)
                .doOnSuccess(resp -> log.info("禁言成功, emUserId={}, groupId={}, duration= {}, cost:{}ms",
                        emUserId, groupId, duration, (System.currentTimeMillis() - begin)))
                .doOnError(err -> {
                    log.error("禁言失败, error = {}, emUserId={}, groupId={}, duration= {}, cost:{}ms"
                            , err.toString(), emUserId, groupId, duration, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse unblockUserSendMsgToGroup(String userId, UserTypeEnum type, String groupId) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.block()
                .unblockUserSendMsgToGroup(emUserId, groupId)
                .doOnSuccess(resp -> log.info("解除禁言成功, userId={}, emUserIdgroupId={}, cost:{}ms"
                        , emUserId, groupId, (System.currentTimeMillis() - begin)))
                .doOnError(err -> {
                    log.error("解除禁言失败, error = {}, emUserId={}, groupId={}, cost:{}ms"
                            , err.toString(), emUserId, groupId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse getUsersBlockedJoinGroup(String groupId) {
        long begin = System.currentTimeMillis();
        List<EMBlock> list = new ArrayList<>();
        CommonResponse vo = CommonResponse.success();
        emService.block()
                .getUsersBlockedJoinGroup(groupId)
                .doOnNext(list::add)
                .doOnError(err -> {
                    log.error("getUsersBlockedJoinGroup fail, error = {}, groupId={}, cost:{}ms"
                            , err.toString(), groupId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .blockLast();
        log.info("getUsersBlockedJoinGroup end, groupId={}, cost:{}ms"
                , groupId, (System.currentTimeMillis() - begin));
        vo.setData(list);
        return vo;
    }

    @Override
    public CommonResponse blockUserJoinGroup(String userId, UserTypeEnum type, String groupId) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.block()
                .blockUserJoinGroup(emUserId, groupId)
                .doOnSuccess(resp -> log.info("blockUserJoinGroup success, emUsername={}, groupId={}, cost:{}ms"
                        , emUserId, groupId, (System.currentTimeMillis() - begin)))
                .doOnError(err -> {
                    log.error("blockUserJoinGroup fail, error = {}, emUsername={}, groupId={}, cost:{}ms"
                            , err.toString(), emUserId, groupId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse unblockUserJoinGroup(String userId, UserTypeEnum type, String groupId) {
        long begin = System.currentTimeMillis();
        CommonResponse vo = CommonResponse.success();
        String emUserId = UserUtil.getEmUserId(userId, type);
        emService.block()
                .unblockUserJoinGroup(emUserId, groupId)
                .doOnSuccess(resp -> log.info("unblockUserJoinGroup success, emUsername={}, groupId={}, cost:{}ms"
                        , emUserId, groupId, (System.currentTimeMillis() - begin)))
                .doOnError(err -> {
                    log.error("unblockUserJoinGroup fail, error = {}, emUsername={}, groupId={}, cost:{}ms"
                            , err.toString(), emUserId, groupId, (System.currentTimeMillis() - begin));
                    vo.setFail();
                    vo.setMsg(err.toString());
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
        return vo;
    }

    @Override
    public CommonResponse unblockUserJoinGroupAndReturnGroup(String userId, String groupId, UserTypeEnum type) {
        // 移出黑名单列表  用户不在黑名单列表也会成功
        log.info("unblockUserJoinGroupAndReturnGroup, emUsername={}, groupId={}", userId, groupId);
        CommonResponse vo = unblockUserJoinGroup(userId, type, groupId);
        if (vo.getCode() != 0) {
            return vo;
        }
        // 加回群聊
        return addGroupMember(groupId, userId, type);
    }

}
