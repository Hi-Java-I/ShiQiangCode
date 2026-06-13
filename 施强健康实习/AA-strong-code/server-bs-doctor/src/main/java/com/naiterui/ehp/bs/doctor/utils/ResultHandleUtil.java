package com.naiterui.ehp.bs.doctor.utils;

import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bp.support.exception.ResponseVO;

/**
 * @author liping
 * @since 2023/5/6
 */
public class ResultHandleUtil {

    public static CommonResponse<Void> ResponseVoChangeToCommonResponse(ResponseVO<Void> response) {
        CommonResponse<Void> commonResponse = new CommonResponse<>();
        if (response != null) {
            commonResponse.setCode(response.getCode());
            commonResponse.setMsg(response.getMsg());
        }
        return commonResponse;
    }

}
