package com.drstrong.health.third.party.push.getui.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.push.getui.service.IGeTuiUserService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 17:36
 */
@RestController
@RequestMapping("/getui/user")
@Slf4j
public class GeTuiUserController {

    @Resource
    private IGeTuiUserService geTuiUserService;

    @GetMapping("/saveOrUpdateCid")
    @ApiOperation(value = "保存更新CID", httpMethod = "POST")
    Result<Void> saveOrUpdateCid(@RequestParam("appTerminalCode") String appTerminalCode, @RequestParam("cid") String cid) {
        geTuiUserService.saveOrUpdateCid(appTerminalCode,cid);
        return Result.success();
    }
}
