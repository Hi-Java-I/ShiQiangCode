package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.vo.GroupSettingVO;
import com.drstrong.health.im.service.ImUserGroupSettingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "用户群聊设置")
@RequestMapping("/im/setting/group")
@RestController
public class ImUserGroupSettingController {

    @Autowired
    private ImUserGroupSettingService imUserGroupSettingService;


    @PostMapping("/top-set")
    @ApiOperation(value = "聊天置顶和取消置顶", httpMethod = "POST")
    public CommonResponse<Void> topGroupChat(@RequestParam("groupId") String groupId,
                                             @RequestParam("top") boolean top) {

        return imUserGroupSettingService.topGroupChat(UserUtil.getUserId(), UserUtil.getIdentityType(), groupId, top);
    }

    @PostMapping("/no-disturbing-set")
    @ApiOperation(value = "消息免打扰设置", httpMethod = "POST")
    public CommonResponse<Void> noDisturbing(@RequestParam("groupId") String groupId,
                                             @RequestParam("noDisturbing") boolean noDisturbing) {

        return imUserGroupSettingService.noDisturbing(UserUtil.getUserId(), UserUtil.getIdentityType(), groupId, noDisturbing);
    }

    @GetMapping("/detail")
    @ApiOperation(value = "查询群聊的置顶和免打扰设置", httpMethod = "GET")
    public CommonResponse<GroupSettingVO> getUserChatGroupSetting(@RequestParam("groupId") String groupId) {

        return imUserGroupSettingService.getUserChatGroupSetting(UserUtil.getUserId(), UserUtil.getIdentityType(), groupId);
    }

    @GetMapping("/top/list")
    @ApiOperation(value = "查询置顶的群聊列表",httpMethod = "GET")
    public CommonResponse<List<String>> getUserTopGroupList(){

        return imUserGroupSettingService.getUserTopGroupList(UserUtil.getUserId(), UserUtil.getIdentityType());
    }

    @GetMapping("/no-disturbing/list")
    @ApiOperation(value = "查询免打扰列表",httpMethod = "GET")
    public CommonResponse<List<String>> getUserNoDisturbGroupList(){

        return imUserGroupSettingService.getUserNoDisturbGroupList(UserUtil.getUserId(), UserUtil.getIdentityType());
    }
}
