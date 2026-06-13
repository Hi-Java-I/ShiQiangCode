package com.naiterui.ehp.bs.cms.modules.recommend.feign.pro;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.assistant.model.request.PrescriptionDeniedEventRequest;
import com.drstrong.health.assistant.remote.api.work.WorkSendEventRemoteApi;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/6/13 10:58
 */
@Component
@Slf4j
public class WorkSendEventRemoteApiPlus {

    @Resource
    private WorkSendEventRemoteApi workSendEventRemoteApi;

    public String prescriptionRecomDenied(PrescriptionDeniedEventRequest request) {
        log.info("调用WorkSendEventRemoteApi创建处方审核失败工单,param:{}", JSONUtil.toJsonStr(request));
        try {
            Result<String> result = workSendEventRemoteApi.prescriptionRecomDenied(request);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("调用WorkSendEventRemoteApi创建处方审核失败工单异常,result:{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("调用WorkSendEventRemoteApi创建处方审核失败工单异常", e);
        }
        return StrUtil.EMPTY;
    }
}
