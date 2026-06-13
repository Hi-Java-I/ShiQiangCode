package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Result;
import com.drstrong.health.assistant.feign.ILeTaoOrgCenterFeignClient;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author liping
 * @version 1.0
 * @title LeTaoOrgCenterFeignPlus
 * @description
 * @create 2023/11/16
 */
@Component
@Slf4j
public class LeTaoOrgCenterFeignPlus {

    @Resource
    private ILeTaoOrgCenterFeignClient leTaoOrgCenterFeignClient;

    public Map<String, Long> mapByStaffSnList(List<String> erpIdList) {
        try {
            log.info("调用中台接口mapByStaffSnList入参为：{}", erpIdList);
            Result<Map<String, Long>> result = leTaoOrgCenterFeignClient.mapByStaffSnList(erpIdList);
            log.info("调用中台接口mapByStaffSnList出参为：{}", result);
            if (result != null && Objects.equals(result.getCode(), 200) && CollUtil.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new HashMap<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[LeTaoOrgCenter服务调用异常:mapByStaffSnList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Long getLetaoUserIdByErpId(String erpId) {
        Map<String, Long> map = mapByStaffSnList(Collections.singletonList(erpId));
        return map.get(erpId);
    }

}
