package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.FaceFacade;
import com.drstrong.health.user.domain.face.FaceContext;
import com.drstrong.health.user.dto.request.face.FaceContextRequest;
import com.drstrong.health.user.dto.response.FaceResponse;
import com.drstrong.health.user.service.face.IFaceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/4 16:53
 * 人脸识别
 */
@Slf4j
@RestController
@RequestMapping("/user/face")
public class FaceController implements FaceFacade {
    @Resource
    private IFaceService faceService;

    @Override
    public Result<FaceResponse> getFace(@RequestBody FaceContextRequest faceContextRequest) {
        return Result.success(faceService.process(BeanUtil.toBean(faceContextRequest, FaceContext.class)));
    }
}
