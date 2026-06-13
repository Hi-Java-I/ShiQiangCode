package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.user.entity.ThirdPartyUserStatus;
import com.drstrong.health.user.service.ucenter.IThirdPartyUserStatusService;
import com.drstrong.health.user.vo.ThirdPartyUserStatusVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/3/31 14:57
 * @ClassName: ThirdPartyUserController
 * @Description : 三方回调user服务Controller
 */
@RestController
@RequestMapping("/inner/third/party")
public class ThirdPartyUserController {

    @Resource
    private IThirdPartyUserStatusService thirdPartyUserStatusService;

    @PostMapping("/review/userStatus")
    @ApiOperation("三方回调保存/修改审核用户状态")
    public Result<Void> reviewUserStatus(@RequestHeader("X-Api-Key") String apiKey,
                                         @RequestBody List<ReviewUserStatusRequest> reviewUserStatusRequestList) {
        thirdPartyUserStatusService.reviewUserStatus(apiKey, reviewUserStatusRequestList);
        return Result.success();
    }

    @GetMapping("/queryUserStatusByPhone")
    @ApiOperation("根据电话查询三方回调医生注册/审核信息")
    public Result<List<ThirdPartyUserStatusVO>> queryUserStatusByPhone(@RequestParam("phone") String phone) {
        return Result.success(thirdPartyUserStatusService.queryUserStatusByPhone(phone));
    }
}
