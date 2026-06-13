package com.drstrong.health.third.party.customForm.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.customForm.remote.DoctorRemoteApi;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @ClassName DoctorRemoteApiPlus
 * @Description
 * @Author xuchenkang
 * @Date 2025/7/30 15:20
 */
@Component
@Slf4j
public class DoctorRemoteApiPlus {

    @Resource
    private DoctorRemoteApi doctorRemoteApi;

    /**
     * 发送量表
     * @param request
     * @return
     */
    public CustomFormFillThirdPartyResponse saveForThirdParty(CustomFormFillThirdPartyRequest request) {
        try {
            Result<CustomFormFillThirdPartyResponse> result = doctorRemoteApi.saveForThirdParty(request);
            log.info("invoke doctorRemoteApi.saveForThirdParty()入参：{}， result;{}", JSON.toJSONString(request), JSON.toJSONString(result));
            if (Objects.nonNull(result) && Boolean.TRUE.equals(result.getSuccess()) ) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke doctorRemoteApi.saveForThirdParty()入参：{}", JSON.toJSONString(request), e);
            throw new BusinessException("发送量表异常");
        }
        throw new BusinessException("发送量表异常");
    }
}
