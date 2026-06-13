package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectOrgFromFacade;
import com.drstrong.health.user.dto.request.activity.ActivityFromDefinitionRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromQrCodeRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromWeChatRequest;
import com.drstrong.health.user.service.activity.IActivityProjectOrgFromService;
import com.drstrong.health.user.vo.activity.ActivityProjectFromQrCodeVO;
import com.drstrong.health.user.vo.activity.ActivityProjectFromWeChatVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgFromVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @ClassName ActivityProjectOrgFromController
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 10:43
 */
@RestController
@RequestMapping("/activity/from")
public class ActivityProjectOrgFromController implements ActivityProjectOrgFromFacade {
    @Autowired
    private IActivityProjectOrgFromService activityProjectOrgFromService;

    @Override
    @ApiOperation(value = "查询表单数据接口", httpMethod = "POST")
    public Result<ActivityProjectOrgFromVO> getFormDefinition(ActivityFromDefinitionRequest request) {
        return Result.success(activityProjectOrgFromService.getFormDefinition(request));
    }

    @Override
    @ApiOperation(value = "获取项目微信分享内容", httpMethod = "POST")
    public Result<ActivityProjectFromWeChatVO> getFormWeChatMessage(ActivityFromWeChatRequest request) {
        return Result.success(activityProjectOrgFromService.getFormWeChatMessage(request));
    }

    @Override
    @ApiOperation(value = "获取项目二维码", httpMethod = "POST")
    public Result<List<ActivityProjectFromQrCodeVO>> getFormQrCodeMessage(List<ActivityFromQrCodeRequest> request) {
        return Result.success(activityProjectOrgFromService.getFormQrCodeMessage(request));
    }
}
