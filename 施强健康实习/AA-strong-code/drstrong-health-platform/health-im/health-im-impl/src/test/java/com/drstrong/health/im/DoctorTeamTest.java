package com.drstrong.health.im;

import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.im.GroupNoticeMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.NoticeMqMsg;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.mq.utils.MqMessageHandler;
import com.drstrong.health.im.service.IGroupService;
import com.drstrong.health.im.service.IImGroupNoticeService;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.im.service.InitService;
import com.drstrong.health.im.util.JacksonUtils;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.GroupOperateRecordDTO;
import com.drstrong.health.imapi.domain.vo.AgreeGroupMemberJoinVO;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;
import com.drstrong.health.imapi.domain.vo.JoinGroupApplyRecordVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.easemob.im.server.EMException;
import com.easemob.im.server.EMService;
import com.easemob.im.server.model.EMKeyValue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import com.easemob.im.shaded.reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author lx
 * @date 2021/11/5 15:20
 */
@SpringBootTest
public class DoctorTeamTest {
    @Autowired
    IGroupService iGroupService;
    @Autowired
    IMessageService iMessageService;

    @Autowired
    IImGroupNoticeService iImGroupNoticeService;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    InitService initService;

    @Autowired
    EMService emService;

    @Value(value = "${health.im.rocketmq.topic.admin-24h-no-handle-notice}")
    private String _24hAdminNotHandleTopic;

    @Test
    public void applyJoinGroup() {
        GroupOperateRecordDTO dto = new GroupOperateRecordDTO();
        dto.setCreatedUserId(1001030L);
        dto.setCreatedBy(6023911L);
        dto.setCreatedUserType(1);
        dto.setCreatedUsername("孙瑜");
        dto.setGroupId("164308944224257");
        dto.setNoticeHeadUrl("/apply/url");
        System.out.println(dto);
        CommonResponse<JoinGroupApplyRecordVO> vo = iGroupService.applyJoinGroup(dto);
        System.out.println(vo);
    }

    @Test
    public void handleApply() {
        CommonResponse<AgreeGroupMemberJoinVO> vo = iGroupService.handleApply(13, 2,
                "https://file.drstrong.cn/user/6746656/feedback/006b057e47b34811bc07cff310a398ac");
        System.out.println(vo);
    }


    @Test
    public void listMyNotice() {
        CommonResponse<List<GroupNoticeVO>> listCommonResponse = iImGroupNoticeService.listMyNotice(1, 6023909L);
        System.out.println(listCommonResponse);
    }

    @Test
    public void sendTextMessage() {

        GroupNoticeMessage groupNoticeMessage = new GroupNoticeMessage();
        groupNoticeMessage.setEventType(Constant.GROUP_EVENT_TYPE.REMOVE_MEMBER);
        groupNoticeMessage.setCreatorType(1);
        groupNoticeMessage.setCreator("admin");
        groupNoticeMessage.setContent("test say hello");

        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        customMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
        customMessageDTO.setFromType(UserTypeEnum.PATIENT);
        customMessageDTO.setFrom("6023853");
        customMessageDTO.setTo("a6025352");
        customMessageDTO.setMsgType(MsgTypeEnum.REMOVE_TEAM_MEMBER.getBusinessType());
        customMessageDTO.setData(JacksonUtils.beanToMap(groupNoticeMessage));
        CommonResponse<MsgVO> response = iMessageService.sendCustomMessage(customMessageDTO, null);
        System.out.println(response);
    }

    @Test
    void testMQ() {
        NoticeMqMsg noticeMqMsg = new NoticeMqMsg();
        noticeMqMsg.setOperateRecordId(88888L);
//        mqMessageHandler.sendDelayMsg("topic_admin_24h_no_handle_notice", null, MqDelayLevelEnum._1_MINUTE.getDelayLevel(), noticeMqMsg);
        mqMessageHandler.sendDelayMsg(_24hAdminNotHandleTopic, null, MqDelayLevelEnum._1_MINUTE.getDelayLevel(), noticeMqMsg);
    }

    @Test
    public void sendTextMessageByAdmin() {

        CommonResponse<MsgVO> response = iMessageService.sendTextMessageToAssistantByAdmin(6025352L, "HELLO 我的");
        System.out.println(response);
    }

    @Test
    public void async() throws ExecutionException, InterruptedException {
        CompletableFuture<CommonResponse<PageResult<ChatRecordVO>>> completableFuture = CompletableFuture.completedFuture("nih").thenApplyAsync(param -> {
            System.out.println("TTTTTTTTTTTTTTTTTTTTTTT" + param);
            CommonResponse<MsgVO> response = iMessageService.sendTextMessageToAssistantByAdmin(6025352L, "HELLO 我的666777");
            System.out.println(response + "2222");
            int a = 1 / 0;
            CommonResponse<PageResult<ChatRecordVO>> userChatRecord = iMessageService.getUserChatRecord(1, 30, CommonConstant.EM_ADMIN, null);
            return userChatRecord;
        }).whenCompleteAsync((pageResultCommonResponse, e) -> {
            System.out.println(pageResultCommonResponse);
            e.printStackTrace();
        });
        completableFuture.join();
    }

    @Test
    public void pageUserHistory() {
        CommonResponse<PageResult<ChatRecordVO>> userChatRecord = iMessageService.getUserChatRecord(1, 30, CommonConstant.EM_ADMIN, null);
        System.out.println(userChatRecord);
    }

    @Test
    public void registerDoctorTeam() {
        CommonResponse response = initService.registerDoctorTeam();
        System.out.println(response);
    }

    @Test
    public void extension(){
        Map<String, Object> map1 = new HashMap<>();
        map1.put("content", "hello");
        map1.put("content2", "world");
        Set<EMKeyValue> of = EMKeyValue.of(map1);
        emService.message()
                .send()
                .fromUser("6023930")
                .toUser("a6025352")
                .command(emCommandMessage -> emCommandMessage.action("40006").params(of))
                .extension(mySet -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("groupId", "987654321");
                    map.put("testField", "hello world");
                    mySet.addAll(EMKeyValue.of(map));
                })
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get("a6025352");
                        System.out.println(msgId);
                    }
                })
                .doOnError(e -> {
                    e.printStackTrace();
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
    }


    @Test
    public void extension2(){
        Map<String, Object> map1 = new HashMap<>();
        map1.put("content", "hello2");
        map1.put("content2", "world");
        Set<EMKeyValue> of = EMKeyValue.of(map1);

        emService.message()
                .send()
                .fromUser("6023930")
                .toUser("6025624")
                .command(emCommandMessage -> emCommandMessage.action("40006").params(of))
                .extension(mySet -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("groupId", "987654321");
                    map.put("testField", "hello world");
                    mySet.addAll(EMKeyValue.of(map));
                })
                .send()
                .doOnSuccess(emSentMessageIds -> {
                    Map<String, String> messageIdsByEntityId = emSentMessageIds.getMessageIdsByEntityId();
                    if (messageIdsByEntityId != null) {
                        // 获取messageId
                        String msgId = messageIdsByEntityId.get("6025624");
                        System.out.println(msgId);
                    }
                })
                .doOnError(e -> {
                    e.printStackTrace();
                })
                .onErrorResume(EMException.class, ignore -> Mono.empty())
                .block();
    }


    @Test
    public void extension3(){
        Map<String, Object> cmdMap = new HashMap<>(1);
        cmdMap.put("content", "content22222222");
        // 扩展内容中添加群组id信息，医助flutter客户端用来移除会话
        Map<String, Object> extensionMap = new HashMap<>(1);
        cmdMap.put("groupId", "lixing");

        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
        cmdMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
        cmdMessageDTO.setAction(MsgTypeEnum.CMD_DISMISS_GROUP.getBusinessType());
        cmdMessageDTO.setFrom("6023930");
        cmdMessageDTO.setFromType(UserTypeEnum.DOCTOR);
        cmdMessageDTO.setTo("6025624");
        cmdMessageDTO.setToType(UserTypeEnum.DOCTOR);
        cmdMessageDTO.setData(cmdMap);
        cmdMessageDTO.setExtension(extensionMap);
        iMessageService.sendCmdMessage(cmdMessageDTO);
    }
}
