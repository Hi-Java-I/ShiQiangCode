package com.drstrong.health.third.party.remote.api.letao;


import cn.strong.common.base.Page;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.model.letao.response.DoctorServiceResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2023/10/23
 */
@Api(tags = "乐桃API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/letao")
public interface DoctorServiceDataRemoteApi {

    @ApiOperation(value = "医生服务数据接口", notes = "医生服务数据接口", httpMethod = "GET")
    @GetMapping("/doctor/service/data")
    Page<DoctorServiceResponse> doctorLevelAndServiceCnt(@RequestParam("month") String month, @RequestParam("curPage") Integer curPage, @RequestParam("pageSize") Integer pageSize);

}
