package com.drstrong.health.third.party.digitalmarketing.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/3/31 15:17
 * @ClassName: IUserFeign
 * @Description : User服务Feign
 */
@FeignClient(name = ServiceNameConstants.HEALTH_USER, path = "/inner/third/party")
public interface IUserFeign {

    @PostMapping("/review/userStatus")
    @ApiOperation("三方回调审核用户状态")
    Result<Void> reviewUserStatus(@RequestHeader("X-Api-Key") String apiKey,
                                  @RequestBody List<ReviewUserStatusRequest> reviewUserStatusRequestList);
}
