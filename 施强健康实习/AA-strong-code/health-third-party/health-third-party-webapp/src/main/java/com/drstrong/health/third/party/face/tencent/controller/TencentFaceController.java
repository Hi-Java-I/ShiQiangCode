package com.drstrong.health.third.party.face.tencent.controller;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.face.tencent.dto.response.TencentResult;
import com.drstrong.health.third.party.face.tencent.service.IFaceService;
import com.drstrong.health.third.party.model.face.tencent.request.TencentFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.request.TencentQueryFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.response.TencentFaceResponse;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/4 14:37
 */
@RestController
@RequestMapping("/inner/face/tencent")
@Slf4j
public class TencentFaceController {
    @Resource(name = "tencentFaceServiceImpl")
    private IFaceService tencentFaceService;

    @PostMapping("/getFaceId")
    @ApiOperation(value = "获取腾讯faceId", httpMethod = "POST")
    Result<TencentFaceResponse> getFaceId(@RequestBody TencentFaceRequest tencentFaceRequest) {
        TencentResult<TencentFaceResponse> faceId = tencentFaceService.getFaceId(tencentFaceRequest);
        if (null != faceId) {
            return faceId.isSuccess() ? Result.success(faceId.getResult()) : Result.failed(faceId.getMsg());
        } else {
            return Result.failed(ResultStatus.ERROR);
        }
    }

    @PostMapping("/queryFaceRecord")
    @ApiOperation(value = "查询腾讯人脸结果", httpMethod = "POST")
    Result<TencentQueryFaceResponse> queryFaceRecord(@RequestBody TencentQueryFaceRequest tencentQueryFaceRequest) {
        TencentResult<TencentQueryFaceResponse> tencentQueryFaceResponseTencentResult = tencentFaceService.queryFaceRecord(tencentQueryFaceRequest);
        if (null != tencentQueryFaceResponseTencentResult) {
            return tencentQueryFaceResponseTencentResult.isSuccess() ? Result.success(tencentQueryFaceResponseTencentResult.getResult()) : Result.failed(tencentQueryFaceResponseTencentResult.getMsg());
        } else {
            return Result.failed(ResultStatus.ERROR);
        }
    }
}
