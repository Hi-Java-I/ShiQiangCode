package com.naiterui.ehp.bs.doctor.fegin;


import cn.strong.common.base.Result;
import com.naiterui.ehp.bs.doctor.config.FeignInterceptorConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;


@FeignClient(name = "health-assistant", configuration = FeignInterceptorConfig.class
)
public interface DpaCmsUserFeignClient {

    @PostMapping(value = "/inner/authority/getAuthorityDeptIdListByErpId")
    Result<List<Long>> getAuthorityDeptIdListByErpId(@RequestParam("erpId") String erpId);
}
