package com.drstrong.health.user.service.face;

import com.drstrong.health.user.domain.face.FaceContext;
import com.drstrong.health.user.dto.response.FaceResponse;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 10:06
 */
public interface IFaceService {
    FaceResponse process(FaceContext faceContext);
}
