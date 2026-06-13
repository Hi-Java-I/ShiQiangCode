package com.drstrong.health.cure.feign;

import cn.strong.common.base.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;
import java.util.Map;

/**
 * @author chengliangliang
 */
@FeignClient(name = "${letao.org.center.feign.client.service-name}", url = "${letao.org.center.feign.client.url}")
public interface ILeTaoOrgCenterFeignClient {

    @PostMapping(value="/inner/staff/mapUserIdsByStaffList")
    Result<Map<String,Long>> mapByStaffSnList(@RequestBody List<String> staffsnList);
}
