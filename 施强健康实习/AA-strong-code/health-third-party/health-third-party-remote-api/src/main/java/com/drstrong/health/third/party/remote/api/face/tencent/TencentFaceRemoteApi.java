package com.drstrong.health.third.party.remote.api.face.tencent;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.face.tencent.request.TencentFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.request.TencentQueryFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.response.TencentFaceResponse;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/4 15:17
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/face/tencent")
@Api(tags = "腾讯云API")
public interface TencentFaceRemoteApi {
    @PostMapping("/getFaceId")
    @ApiOperation(value = "获取腾讯faceId", httpMethod = "POST")
    Result<TencentFaceResponse> getFaceId(@RequestBody TencentFaceRequest tencentFaceRequest);

    @PostMapping("/queryFaceRecord")
    @ApiOperation(value = "查询腾讯人脸结果", httpMethod = "POST")
    Result<TencentQueryFaceResponse> queryFaceRecord(@RequestBody TencentQueryFaceRequest tencentQueryFaceRequest);
}
