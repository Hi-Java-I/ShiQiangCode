package com.naiterui.ehp.bs.doctor.remote.pro;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.FaceFacade;
import com.drstrong.health.user.dto.request.face.FaceContextRequest;
import com.drstrong.health.user.dto.response.FaceResponse;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/10 9:40
 */
@Component
@Slf4j
public class FaceRemoteApiPlus {
    @Resource
    private FaceFacade faceFacade;


    public Result<FaceResponse> getFace(FaceContextRequest faceContextRequest) {
        Ensure.that(faceContextRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<FaceResponse> face = faceFacade.getFace(faceContextRequest);
            if (null != face) {
                return face;
            } else {
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } catch (Exception e) {
            log.error("远程调用用户服务，获取刷脸参数失败,参数：{}", faceContextRequest, e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }

    }
}
