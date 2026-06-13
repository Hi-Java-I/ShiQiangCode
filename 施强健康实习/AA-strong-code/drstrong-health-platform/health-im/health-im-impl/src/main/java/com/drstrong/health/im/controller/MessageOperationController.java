package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.dto.MessageOperationDTO;
import com.drstrong.health.im.entity.MessageOperationStats;
import com.drstrong.health.im.manager.MessageOperationManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@Api(tags = "消息操作管理")
@RestController
@RequestMapping("/message/operation")
public class MessageOperationController {

    @Autowired
    private MessageOperationManager messageOperationManager;

    @PostMapping("/like")
    @ApiOperation(value = "点赞消息", httpMethod = "POST")
    public Result<Void> likeMessage(@RequestBody @Valid MessageOperationDTO dto) {
        dto.setOperationType(MessageOperationStats.OPERATION_TYPE_LIKE).setUcUserId(UserUtil.getUserId()).setRole(UserUtil.getRole());
        messageOperationManager.commonMessageOperate(dto);
        return Result.success();
    }

    @PostMapping("/dislike")
    @ApiOperation(value = "点踩消息", httpMethod = "POST")
    public Result<Void> dislikeMessage(@RequestBody @Valid MessageOperationDTO dto) {
        dto.setOperationType(MessageOperationStats.OPERATION_TYPE_DISLIKE).setUcUserId(UserUtil.getUserId()).setRole(UserUtil.getRole());
        messageOperationManager.commonMessageOperate(dto);
        return Result.success();
    }

    @PostMapping("/recall")
    @ApiOperation(value = "撤回消息", httpMethod = "POST")
    public Result<Void> recallMessage(@RequestBody @Valid MessageOperationDTO dto) {
        dto.setOperationType(MessageOperationStats.OPERATION_TYPE_RECALL).setUcUserId(UserUtil.getUserId()).setRole(UserUtil.getRole());
        messageOperationManager.commonMessageOperate(dto);
        return Result.success();
    }

}