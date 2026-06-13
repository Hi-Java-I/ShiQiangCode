package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.activity.ActivityFromDefinitionRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromQrCodeRequest;
import com.drstrong.health.user.dto.request.activity.ActivityFromWeChatRequest;
import com.drstrong.health.user.vo.activity.ActivityProjectFromQrCodeVO;
import com.drstrong.health.user.vo.activity.ActivityProjectFromWeChatVO;
import com.drstrong.health.user.vo.activity.ActivityProjectOrgFromVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @ClassName ActivityProjectOrgGroupFacade
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:37
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/activity/from")
@Api(tags = "活动项目表单API")
public interface ActivityProjectOrgFromFacade {

    @PostMapping("/getFormDefinition")
    @ApiOperation(value = "获取项目活动表单", httpMethod = "POST")
    Result<ActivityProjectOrgFromVO> getFormDefinition(@RequestBody ActivityFromDefinitionRequest request);

    @PostMapping("/getFormWeChatMessage")
    @ApiOperation(value = "获取项目微信分享内容", httpMethod = "POST")
    Result<ActivityProjectFromWeChatVO> getFormWeChatMessage(@RequestBody ActivityFromWeChatRequest request);

    @PostMapping("/getFormQrCodeMessage")
    @ApiOperation(value = "获取项目二维码", httpMethod = "POST")
    Result<List<ActivityProjectFromQrCodeVO>> getFormQrCodeMessage(@RequestBody List<ActivityFromQrCodeRequest> request);
}
