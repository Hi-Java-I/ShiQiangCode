/*
package com.drstrong.health.im;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.domain.dto.GroupChatRecordDTO;
import com.drstrong.health.im.domain.dto.UpdateRelationDTO;
import com.drstrong.health.im.domain.entity.Patient;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.manager.ImGroupManager;
import com.drstrong.health.im.manager.ImMessageManager;
import com.drstrong.health.im.manager.ImUserManager;
import com.drstrong.health.im.mapper.PatientMapper;
import com.drstrong.health.im.service.*;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.util.EmUtils;
import com.drstrong.health.imapi.domain.dto.CreateGroupDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.easemob.im.server.EMService;
import com.easemob.im.server.model.EMKeyValue;
import com.easemob.im.server.model.EMSentMessageIds;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;

@SpringBootTest
class HealthImServiceApplicationTests {

    @Autowired
    private ImGroupManager groupManager;

    @Autowired
    ImUserManager imUserManager;

    @Autowired
    private IUserService userService;

    @Autowired
    private EMService emService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private PatientMapper mapper;

    @Autowired
    private IChatRecordMongoService chatRecordMongoService;

    @Autowired
    private ImMessageManager messageManager;

    @Autowired
    private EmUtils emUtils;

    @Test
    public void testCreateGroup2() {
        GroupMemberDTO dto = new GroupMemberDTO();
        dto.setUserId(6023927L);
        CreateGroupDTO createGroupDTO = new CreateGroupDTO()
                .setGroupName("gxtest-Winter").setDescription("gxtest-Winter的医患群聊").setMaxMembers(50)
                .setGroupMembers(Arrays.asList(dto))
                .setOwner(6023942L);
        CommonResponse group = groupManager.createPublicGroup(createGroupDTO);
        System.out.println(group);
    }

    @Test
    public void testCreateGroup() {
        GroupMemberDTO dto = new GroupMemberDTO();
        dto.setUserId(201L);
        CreateGroupDTO createGroupDTO = new CreateGroupDTO()
                .setGroupName("xsh-group1").setDescription("group1").setMaxMembers(200)
                .setGroupMembers(Arrays.asList(dto))
                .setOwner(201L);
        CommonResponse group = groupManager.createPublicGroup(createGroupDTO);
        System.out.println(group);
    }

   */
/* @Test
    public void testAddGroupMember() {
        CommonResponse result = groupManager.addGroupMember("157949417816073", "xsh-test2");
        System.out.println(result);
    }
*//*


    @Test
    public void listAllGroupMembers() {
        CommonResponse responseVO = groupManager.listAllGroupMembers("156318244601857");
        System.out.println(responseVO);
    }

    @Test
    public void getGroupDetail() {
        CommonResponse responseVO = groupManager.getGroupDetail("156318244601857");
        System.out.println(responseVO);
    }

    @Test
    public void removeGroupMember() {
        CommonResponse responseVO = groupManager.removeGroupMember("157949417816073", "xsh-test2",
                UserTypeEnum.ASSISTANT);
        System.out.println(responseVO);
    }

    @Test
    public void destroyGroup() {
        CommonResponse responseVO = groupManager.destroyGroup("156318244601857");
        System.out.println(responseVO);
    }

    @Test
    public void getUsersBlockedSendMsgToGroup() {
        CommonResponse responseVO = groupManager.getUsersBlockedSendMsgToGroup("156318244601857");
        System.out.println(responseVO);
    }

    */
/*@Test
    public void blockUserSendMsgToGroup() {
        CommonResponse responseVO = groupManager.blockUserSendMsgToGroup("xsh-test1", Use"156318244601857",
                Duration.ofSeconds(100));
        System.out.println(responseVO);
    }

    @Test
    public void unblockUserSendMsgToGroup() {
        CommonResponse responseVO = groupManager.unblockUserSendMsgToGroup("xsh-test2", "156318244601857");
        System.out.println(responseVO);
    }

    @Test
    public void getUsersBlockedJoinGroup() {
        CommonResponse responseVO = groupManager.getUsersBlockedJoinGroup("156318244601857");
        System.out.println(responseVO);
    }

    @Test
    public void blockUserJoinGroup() {
        CommonResponse responseVO = groupManager.blockUserJoinGroup("xsh-test1", "156318244601857");
        System.out.println(responseVO);
    }

    @Test
    public void unblockUserJoinGroup() {
        CommonResponse responseVO = groupManager.unblockUserJoinGroup("xsh-test2", "156318244601857");
        System.out.println(responseVO);
    }

    @Test
    public void unblockUserJoinGroupAndReturnGroup() {
        CommonResponse responseVO = groupManager.unblockUserJoinGroupAndReturnGroup("xsh-test1", "156318244601857");
        System.out.println(responseVO);
    }*//*


    */
/*@Test
    public void register() {
        EmUserDTO emUser = new EmUserDTO();
        emUser.setUserId(100000000000L);
        CommonResponse responseVO = userService.register(emUser);
        System.out.println(responseVO);

        EmUserDTO emUser1 = new EmUserDTO();
        emUser1.setUserId(100000000001L);
        CommonResponse responseVO1 = userService.register(emUser1);
        System.out.println(responseVO1);
    }*//*


    @Test
    public void sendMsg() {

        Set<String> toGroups = new HashSet<>();
        toGroups.add("156978893619201");
        toGroups.add("156978920882177");
        EMSentMessageIds block = emService.message().send().fromUser("xsh-test").toGroups(toGroups)
                .text(msg -> msg.text("测试发送多条消息")).send().block(Duration.ofSeconds(999));
        System.out.println(block);
    }

    @Test
    public void sendCustomMsg() {
        CustomMessageDTO dto = new CustomMessageDTO();
        dto.setTo("158623968854017");
        dto.setChatType("chatgroups");
        dto.setMsgType(21002);
        Map<String, Object> data = new HashMap<>();
        data.put("param1", 888);
        data.put("param2", "nice");
        dto.setData(data);
        CommonResponse<MsgVO> stringCommonResponse = messageService.sendCustomMessage(dto);
        System.out.println(stringCommonResponse);
    }


    @Test
    public void setUsername() {
        EmUserDTO emUserDTO = new EmUserDTO();
        emUserDTO.setUsername("walle");
        emUserDTO.setUserId(13307010104L);
        userService.setEmUserNickname(emUserDTO);
    }


    @Test
    public void setCreateGroup() {
        CreateGroupDTO dto = new CreateGroupDTO();
        GroupMemberDTO ownerInfo = new GroupMemberDTO().setHeadUrl("https://img.drstrong.cn/doctor/images/photo/10069/2033c582-24ea-4c0e-a28c-7ccb39cf2b46.jpg")
                .setIdentityType(1).setUsername("回回测试医生").setUserId(1616782L);
        GroupMemberDTO member = new GroupMemberDTO().setHeadUrl("https://img.drstrong.cn/doctor/images/photo/4965/b3ae363f-ddd6-46f8-84ef-0222a24ab4d6.jpg")
                .setIdentityType(0).setUsername("苏超慧").setUserId(1610883L);
        dto.setOwner(1616782L).setGroupName("回回测试医生-苏超慧的医患群").setOwnerInfo(ownerInfo).setGroupMembers(Arrays.asList(member));
        groupService.initCreateGroup(dto);

    }

    @Test
    public void testUpdate() {
        Patient patient = patientService.getById(1000777L);
        System.out.println(patient);
        Patient ucId = mapper.getUcId();
        System.out.println(ucId.getId());
        System.out.println(ucId.getUcUserId());

        List<UpdateRelationDTO> dtos = new ArrayList<>();
        dtos.add(new UpdateRelationDTO().setDoctorId(1001159L).setPatientId(1000771L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001159L).setPatientId(1000777L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001159L).setPatientId(1000652L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001159L).setPatientId(100076449L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001160L).setPatientId(1000772L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001160L).setPatientId(1000773L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001170L).setPatientId(1000153L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001170L).setPatientId(1000771L));
        dtos.add(new UpdateRelationDTO().setDoctorId(1001170L).setPatientId(100076449L));

        System.out.println("begin");
        patientPersonalDoctorService.updateRelationBatch(dtos);
        System.out.println("end");

    }

    @Test
    public void getToken() {
        emUtils.getAdminToken();
    }

    @Test
    public void getTransaction() {
        groupService.testAopProxy();
    }

    @Test
    public void chatRecord() throws ParseException {
        GroupChatRecordDTO dto = new GroupChatRecordDTO().setGroupId("159582696570881")
                .setPage(1).setPageSize(30).setMsgId(919380438902900516L);
        Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2009-01-01 00:00:00");
        PageResult<ChatRecordVO> chatRecord = chatRecordMongoService.getChatRecord(dto, date);
        System.out.println(chatRecord);
    }

    @Test
    public void getSendMsg() {
        //messageManager.sendTextMessageToGroup("6023941", "159775163744257", "测试下服务端发消息，能收到吗？？");
        //messageManager.sendTextMessageToGroup("6023941", "159775163744257", "您好！很高兴为您提供咨询~请开始描述您的症状和问题吧~");
        */
/*Set<EMKeyValue> emKeyValueSet =  new HashSet<>();
        Map<String , Object> map = new HashMap<>();
        map.put("a", "1");
        map.put("b", "1");
        map.put("c", "1");
        map.put("d", "4");
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(map);
        CommonResponse<MsgVO> msgVOCommonResponse = messageManager.
                sendCustomMessageToGroup("6023942", "159783490486273", "2001000", emKeyValues);
        System.out.println(msgVOCommonResponse.getCode());*//*

        messageManager.sendTextMessageToGroup("6024342", "160769435041793", "终止交易");
    }
}
*/
