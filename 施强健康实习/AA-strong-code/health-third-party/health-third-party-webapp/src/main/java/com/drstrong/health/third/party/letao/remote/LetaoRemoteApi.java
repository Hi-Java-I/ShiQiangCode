package com.drstrong.health.third.party.letao.remote;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.letao.response.DoctorServiceResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = "letaoRemoteApi", url = "${letao.base.url}", configuration = RouteFeignHeaderConfig.class)
public interface LetaoRemoteApi {

    @ApiOperation("医生评价、跟进数查询")
    @GetMapping("/napi/fim/api/unauth/servicefees/hospitals/doctors/page.htm")
    Result<Page<DoctorServiceResponse>> doctorLevelAndServiceCnt(@RequestParam("month") String month, @RequestParam("curPage") Integer curPage, @RequestParam("pageSize") Integer pageSize);
}
