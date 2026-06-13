package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.order.feign.ICureFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/5 16:50
 */
@Component
@Slf4j
public class CureRemotePlus {

    @Resource
    private ICureFeignClient cureFeignClient;

    public List<TreatmentServiceFeeSettingLogResponse> getByParentSnList(List<String> parentSnList) {
        if (CollUtil.isEmpty(parentSnList)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<TreatmentServiceFeeSettingLogResponse>> result = cureFeignClient.getByParentSnList(parentSnList);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("invoke com.drstrong.health.order.remote.outer.plus.CureRemotePlus.getByParentSnList fail, request:{}, result:{}", JSONUtil.toJsonStr(parentSnList), JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("invoke com.drstrong.health.order.remote.outer.plus.CureRemotePlus.getByParentSnList fail, request:{}", JSONUtil.toJsonStr(parentSnList), e);
        }
        return Collections.emptyList();
    }
}
