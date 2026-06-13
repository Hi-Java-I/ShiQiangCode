package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.vo.MsgTemplateVO;
import com.drstrong.health.im.service.ImMsgTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "消息模板")
@RequestMapping("/im/msg-template")
@RestController
public class ImMsgTemplateController {

    @Autowired
    private ImMsgTemplateService imMsgTemplateService;

    @GetMapping("/list")
    @ApiOperation(value = "获取自定义快速回复列表", httpMethod = "GET")
    @ApiImplicitParam(name = "userType", value = "用户类型，0患者，1医生，6医助", required = true,
            dataType = "integer", paramType = "query")
    public CommonResponse<List<MsgTemplateVO>> getMsgTemplateList(@RequestParam("userType") Integer userType) {
        return imMsgTemplateService.getMsgTemplateList(UserUtil.getUserId(), userType);
    }

    @PostMapping("/add")
    @ApiOperation(value = "添加自定义快速回复模板", httpMethod = "POST")
    @ApiImplicitParam(name = "content", value = "模板内容", required = true, dataType = "string", paramType = "body")
    public CommonResponse<MsgTemplateVO> addMsgTemplate(@RequestParam("content") String content) {

        return imMsgTemplateService.addMsgTemplate(UserUtil.getUserId(), content);
    }

    @PostMapping("/remove")
    @ApiOperation(value = "批量删除自定义快速回复模板", httpMethod = "POST")
    @ApiImplicitParam(name = "templateIds", value = "模板id列表", required = true, dataType = "list<Long>", paramType = "body")
    public CommonResponse<Void> removeMsgTemplate(@RequestParam("templateIds") List<Long> templateIds) {

        return imMsgTemplateService.removeMsgTemplate(UserUtil.getUserId(), templateIds);
    }

    @PostMapping("/update")
    @ApiOperation(value = "修改自定义快速回复模板", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "templateId", value = "模板id列表", required = true,
            dataType = "long", paramType = "body"),
            @ApiImplicitParam(name = "content", value = "模板id列表", required = true,
                    dataType = "string", paramType = "body")})
    public CommonResponse<MsgTemplateVO> updateMsgTemplate(@RequestParam("templateId") Long templateId,
                                                           @RequestParam("content") String content) {

        return imMsgTemplateService.updateMsgTemplate(UserUtil.getUserId(), templateId, content);
    }

}
