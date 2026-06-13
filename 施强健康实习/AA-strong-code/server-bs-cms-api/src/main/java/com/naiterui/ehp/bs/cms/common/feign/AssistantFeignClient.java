package com.naiterui.ehp.bs.cms.common.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * 医助
 */
//@FeignClient(name = "asd", url = "${ehp.domain.asd}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.ASSISTANT, configuration = FeignConfiguration.class)
public interface AssistantFeignClient {

    @PostMapping("inner/assistant/representResign")
    void representResign(@RequestParam("erpId")String erpId) throws BusinessException;

}
