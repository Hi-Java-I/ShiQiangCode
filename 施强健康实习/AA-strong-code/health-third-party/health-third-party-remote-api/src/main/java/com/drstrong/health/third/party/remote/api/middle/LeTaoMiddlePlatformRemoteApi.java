package com.drstrong.health.third.party.remote.api.middle;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.middle.AddStudentWithDoctorRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 中台远程接口
 *
 * @author liuqiuyi
 * @date 2025/5/8 15:55
 */
@Api(tags = "乐桃中台远程接口封装")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/letao/middle")
public interface LeTaoMiddlePlatformRemoteApi {
    /**
     * 通过健康医生添加学生
     *
     * @author liuqiuyi
     * @date 2025/5/8 16:08
     */
    @ApiOperation(value = "通过健康医生添加学生", httpMethod = "POST")
    @PostMapping(value = "/addStudentWithDoctor")
    Result<Void> addStudentWithDoctor(@Valid @RequestBody AddStudentWithDoctorRequest addStudentWithDoctorRequest);
}
