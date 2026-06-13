package com.naiterui.ehp.bs.cms.modules.oms.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.HealthLogVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.LOG)
public interface LogFeign {

    @GetMapping("/log/queryLogEntry")
    Result<List<HealthLogVO>> queryLogEntry(@RequestParam("source") String source, @RequestParam("businessId") String businessId);
}
