package com.naiterui.ehp.bs.cms.modules.supervision.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "im", url = "${ehp.domain.im}", configuration = BusinessFeignClientsConfiguration.class)
public interface IMFeignClient {

    @PostMapping("/session/details/content")
    String sessionDetailsContent(@RequestParam("sessionId") String sessionId) throws BusinessException;
    
    @PostMapping("/session/details/lastContent")
    Object sessionDetailsContent(@RequestBody List<String> sessionIds) throws BusinessException;

}
