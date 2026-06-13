package com.naiterui.ehp.bs.cms.common.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.im.ListLongBO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


@RequestMapping("inner")
@FeignClient(name = "im", url = "${ehp.domain.im}", configuration = BusinessFeignClientsConfiguration.class)
public interface IMFeignClient {

    @PostMapping("/modifyGroup")
    void modifyGroup(@RequestBody ListLongBO doctorList) throws BusinessException;

}
