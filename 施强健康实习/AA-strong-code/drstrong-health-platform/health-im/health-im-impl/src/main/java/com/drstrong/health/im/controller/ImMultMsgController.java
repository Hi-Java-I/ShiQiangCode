package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.dto.MultMsgSaveDTO;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.service.IImMultMsgService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "多选消息")
@RequestMapping("/mult-msg")
@RestController
@Slf4j
public class ImMultMsgController {

    @Resource
    private IImMultMsgService multMsgService;

    @PostMapping("/save-and-send")
    @ApiOperation(value = "保存并发送多选消息", httpMethod = "POST")
    public CommonResponse<String> saveAndSend(@RequestBody @Valid MultMsgSaveDTO multMsgSaveDTO) {
        return multMsgService.saveAndSend(multMsgSaveDTO);
    }

    @GetMapping("/detail")
    @ApiOperation(value = "获取多选消息详情", httpMethod = "GET")
    public CommonResponse<List<ChatRecordVO>> get(@RequestParam String multMsgId) {
        return multMsgService.get(multMsgId);
    }

}
