package com.drstrong.health.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.EmUserTypeMapEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.im.MultMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.dto.MultMsgSaveDTO;
import com.drstrong.health.im.domain.mongo.ImMultMsg;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.service.IGroupService;
import com.drstrong.health.im.service.IImMultMsgService;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.im.service.mongo.ImMultMsgMongoService;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ImMultMsgServiceImpl implements IImMultMsgService {

    @Resource
    private ImMultMsgMongoService multMsgMongoService;

    @Resource
    private IMessageService messageService;

    @Resource
    private IGroupService groupService;

    @Resource
    private UcUserFacade ucUserFacade;

    @Value("${health.im.mult-msg.display-count:3}")
    private Integer multMsgDisplayCount;


    @Override
    public CommonResponse<String> saveAndSend(MultMsgSaveDTO multMsgSaveDTO) {
        // 校验当前人是否还在该群中
        Integer emUserType = EmUserTypeMapEnum.getEmUserTypeByUserType(UserUtil.getRole());
        CommonResponse<Void> response = groupService.isInGroup(UserUtil.getUserId(), emUserType, multMsgSaveDTO.getTo());
        if (!response.isSuccess()) {
            return CommonResponse.fail(response.getMsg());
        }
        // 构建多选消息
        ImMultMsg multMsg = buildImMultMsg(multMsgSaveDTO);
        // 入库
        multMsgMongoService.save(multMsg);
        // 发送消息
        sendMultMsg(multMsg);
        return CommonResponse.success(multMsg.get_id());
    }

    @Override
    public CommonResponse<List<ChatRecordVO>> get(String multMsgId) {
        ImMultMsg multMsg = multMsgMongoService.get(multMsgId);
        if (multMsg == null) {
            return CommonResponse.fail("消息不存在");
        }
        List<Long> msgIds = multMsg.getMsgIds();
        if (CollectionUtils.isEmpty(msgIds)) {
            return CommonResponse.fail("消息内容不存在");
        }
        List<ChatRecordVO> chatRecordVOS = messageService.getByMsgId(msgIds);
        // 撤回消息客户端正常展示
        chatRecordVOS.forEach(chatRecordVO -> chatRecordVO.setMsgStatus(0));
        return CommonResponse.success(chatRecordVOS);
    }

    private ImMultMsg buildImMultMsg(MultMsgSaveDTO multMsgSaveDTO) {
        Long userId = UserUtil.getUserId();
        Integer userRole = UserUtil.getRole();

        ImMultMsg multMsg = new ImMultMsg();
        multMsg.setFrom(UserUtil.getEmUserId(userId, userRole));
        multMsg.setTo(multMsgSaveDTO.getTo());
        multMsg.setResource(multMsgSaveDTO.getResource());
        multMsg.setResourceType(multMsgSaveDTO.getResourceType());
        multMsg.setMsgIds(multMsgSaveDTO.getMsgIds());
        multMsg.setCreateTime(new Date());
        return multMsg;
    }

    private void sendMultMsg(ImMultMsg multMsg) {
        Long userId = UserUtil.getUserId();
        Integer userRole = UserUtil.getRole();

        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setFrom(String.valueOf(userId));
        // 用户角色类型转环信用户角色类型
        messageDTO.setFromType(EmUserTypeMapEnum.getUserTypeEnumByUserRole(userRole));
        messageDTO.setTo(multMsg.getTo());
        messageDTO.setMsgType(MsgTypeEnum.MULT_MSG.getBusinessType());

        // 构建具体卡片消息内容
        MultMessage multMessage = buildSendMultMsg(multMsg);
        messageDTO.setData(BeanUtil.beanToMap(multMessage));

        CommonResponse<MsgVO> response = messageService.sendCustomMessage(messageDTO, null);
        log.info("发送多选消息，param={}, result={}", messageDTO, response);
    }

    private MultMessage buildSendMultMsg(ImMultMsg multMsg){
        MultMessage multMessage = new MultMessage();
        multMessage.setMultMsgId(multMsg.get_id());
        multMessage.setResource(multMsg.getResource());
        multMessage.setResourceType(multMsg.getResourceType());

        // 当前人的姓名作为多选消息的title
        Result<SimpleUcUserVO> result = ucUserFacade.getUcUserInfoById(UserUtil.getUserId());
        String userName = Optional.ofNullable(result).map(Result::getData).map(SimpleUcUserVO::getRealName).orElse("");
        multMessage.setTitle(userName);

        multMessage.setMessages(getMessagesJsonStr(multMsg.getMsgIds()));
        return multMessage;
    }

    /**
     * 获取展示消息内容Json字符串
     *
     * @param msgIds
     * @return {@link String}
     */
    private String getMessagesJsonStr(List<Long> msgIds) {
        // 默认取前三条展示到卡片消息上
        if (msgIds.size() > multMsgDisplayCount) {
            msgIds = msgIds.stream().limit(multMsgDisplayCount).collect(Collectors.toList());
        }
        List<ChatRecordVO> chatRecordList = messageService.getByMsgId(msgIds);
        if (CollectionUtils.isEmpty(chatRecordList)) {
            log.error("发送多选消息时，根据msgIds未查询到数据, msgIds={}", msgIds);
            return "";
        }
        List<String> messages = chatRecordList.stream()
                .filter(chatRecordVO -> Objects.equals(chatRecordVO.getMsgType(), MsgTypeEnum.TXT.getBusinessType())
                                        || Objects.equals(chatRecordVO.getMsgType(), MsgTypeEnum.IMG.getBusinessType()))
                .map(this::getSimpleMsgStr)
                .collect(Collectors.toList());
        return JSONUtil.toJsonStr(messages);
    }

    /**
     * 将ChatRecordVO转换成简单字符串消息，例：
     * 患者：[图片]
     * 医生：你好
     *
     * @param chatRecordVO
     * @return {@link String}
     */
    private String getSimpleMsgStr(ChatRecordVO chatRecordVO){
        // 根据发送者获取用户类型，医助和bd都显示医生助手
        UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(chatRecordVO.getFrom());
        if (Objects.equals(userTypeEnum, UserTypeEnum.ASSISTANT)) {
            userTypeEnum = UserTypeEnum.DOCTOR_ASSISTANT;
        }

        // 拼接消息
        StringBuilder sb = new StringBuilder();
        sb.append(userTypeEnum.getDescription());
        sb.append("：");
        if (Objects.equals(chatRecordVO.getMsgType(), MsgTypeEnum.IMG.getBusinessType())) {
            sb.append("[图片]");
            return sb.toString();
        }
        String msg = (String) chatRecordVO.getBodies().getOrDefault("msg", "");
        sb.append(msg);
        return sb.toString();
    }
}
