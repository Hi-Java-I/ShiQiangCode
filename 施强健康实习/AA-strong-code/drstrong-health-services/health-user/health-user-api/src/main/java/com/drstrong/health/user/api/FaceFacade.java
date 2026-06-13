package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.request.face.FaceContextRequest;
import com.drstrong.health.user.dto.response.FaceResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/8 19:33
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/face")
@Api(tags = "用户中心刷脸API")
public interface FaceFacade {
    @ApiOperation("获取刷脸参数")
    @PostMapping("/getFace")
    Result<FaceResponse> getFace(@RequestBody FaceContextRequest faceContextRequest);
}
