package com.drstrong.health.im.controller;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.im.service.IChatSummaryService;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryPushVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;
import com.drstrong.health.imapi.domain.vo.CreateChatSummaryVO;
import com.drstrong.health.imapi.domain.vo.UpdateChatSummaryImageVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * 沟通小结相关
 */
@Api(tags = "沟通小结")
@RequestMapping("/im/chat-summary")
@RestController
@Slf4j
public class ImChatSummaryController {

    @Resource
    private IChatSummaryService chatSummaryService;

    @PostMapping("/create")
    @ApiOperation(value = "创建-沟通小结", httpMethod = "POST")
    public CommonResponse<String> createChatSummary(@RequestBody @Valid CreateChatSummaryVO createDTO) {
        if (createDTO.getContents().length() > 500) return CommonResponse.fail("内容过长");
        if (createDTO.getMsgIdList().size() > 99) return CommonResponse.fail("消息过多");
        createDTO.setCreateBy(UserUtil.getUserId());
        createDTO.setCreateByIdentityType(UserUtil.getRole());
        createDTO.setChangeBy(UserUtil.getUserId());
        createDTO.setChangeByIdentityType(UserUtil.getRole());
        if (createDTO.getGroupType() == null) {
            createDTO.setGroupType(2);
        }
        log.info("rpc createChatSummary start CreateChatSummaryDTO:{}", JSONUtil.toJsonStr(createDTO));
        return CommonResponse.success(chatSummaryService.createChatSummary(createDTO));
    }

    @PostMapping("/pushAiGuideConsultChatSummary")
    @ApiOperation(value = "创建-沟通小结", httpMethod = "POST")
    public CommonResponse<String> pushAiGuideConsultChatSummary(@RequestBody CreateChatSummaryVO createDTO) {
        createDTO.setCreateByIdentityType(AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue());
        createDTO.setChangeByIdentityType(AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue());
        createDTO.setCreateBy(0L);
        createDTO.setChangeBy(0L);
        log.info("pushAiGuideConsultChatSummary start CreateChatSummaryDTO:{}", JSONUtil.toJsonStr(createDTO));
        chatSummaryService.pushAiGuideConsultChatSummary(createDTO);
        return CommonResponse.success();
    }

    @PostMapping("/update")
    @ApiOperation(value = "修改-沟通小结", httpMethod = "POST")
    public CommonResponse<Void> updateChatSummary(@RequestBody @Valid ChatSummaryUpdateVO updateDTO) {
        updateDTO.setChangeBy(UserUtil.getUserId());
        updateDTO.setChangeByIdentityType(UserUtil.getRole());
        log.info("rpc updateChatSummary start ChatSummaryUpdateDTO:{}", updateDTO);
        ChatSummary chatSummary = chatSummaryService.getById(updateDTO.getChatSummaryId());
        if (chatSummary == null) {
            log.warn("沟通小结不存在 chatSummaryId:{}", updateDTO.getChatSummaryId());
            return CommonResponse.fail("沟通小结不存在");
        }
        if ((Objects.isNull(chatSummary.getType()) || chatSummary.getType() == 0) && updateDTO.getContents().length() > 500) {
            return CommonResponse.fail("内容过长");
        }
        chatSummaryService.updateChatSummary(updateDTO, chatSummary.getGroupId());
        return new CommonResponse<>();
    }

    /**
     * 沟通小结转发至对应的医患群（四方会话）
     * @param pushVO
     * @return
     */
    @PostMapping("/push")
    @ApiOperation(value = "推送-沟通小结", httpMethod = "POST")
    public CommonResponse<Void> pushChatSummary(@RequestBody @Valid ChatSummaryPushVO pushVO) {
        log.info("rpc pushChatSummary start chatSummaryId:{} userType:{} ucId:{}", pushVO, UserUtil.getIdentityType(), UserUtil.getUserId());
        chatSummaryService.pushChatSummary(pushVO.getChatSummaryId(), pushVO.getDoctorPatientGroupId(), pushVO.getWorkOrderId(), pushVO.getDoctorAssistantName(), UserUtil.getIdentityType(), UserUtil.getUserId());
        return new CommonResponse<>();
    }

    @GetMapping("/get-chat-record")
    @ApiOperation(value = "查询-沟通小结-聊天记录", httpMethod = "GET")
    public CommonResponse<List<ChatRecordDTO>> getChatRecord(@RequestParam("chatSummaryId") String chatSummaryId) {
        log.info("rpc getChatRecord start getChatRecord:{}",chatSummaryId);
        return  CommonResponse.success(chatSummaryService.getChatRecord(chatSummaryId));
    }

    @GetMapping(value = "/get-by-msgId")
    @ApiOperation(value = "通过msgId获取", httpMethod = "GET")
    public CommonResponse<List<ChatRecordDTO>> getGroupChatRecord(@RequestParam("msgIdList") List<Long> msgIdList, @RequestParam("groupId") String groupId) {
        List<ChatRecordDTO> r = chatSummaryService.getChatRecordDTOByMsgId(msgIdList, groupId);
        return CommonResponse.success(r);
    }

    @PostMapping("/updateChatSummaryImage")
    public CommonResponse<Void> updateChatSummaryImage(@RequestBody UpdateChatSummaryImageVO updateChatSummaryImageVO) {
        chatSummaryService.updateChatSummaryImage(updateChatSummaryImageVO);
        return CommonResponse.success();
    }

}
