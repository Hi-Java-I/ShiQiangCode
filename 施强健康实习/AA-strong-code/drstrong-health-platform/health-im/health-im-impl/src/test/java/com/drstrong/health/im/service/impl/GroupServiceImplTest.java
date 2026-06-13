package com.drstrong.health.im.service.impl;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.im.service.IGroupService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GroupServiceImplTest {

    @Resource
    IGroupService groupService;

    @Test
    void blockUserSendMsgToGroup() {
        groupService.blockUserSendMsgToGroup(6032843L, UserTypeEnum.ASSISTANT,"164783802351646",null);
    }

    @Test
    void unblockUserSendMsgToGroup() {
        groupService.unblockUserSendMsgToGroup(6032843L, UserTypeEnum.ASSISTANT,"164783802351646");
    }
}