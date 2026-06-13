package com.drstrong.health.third.party.middle.feign;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.middle.AddStudentWithDoctorRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 中台的远程接口
 *
 * @author liuqiuyi
 * @date 2025/5/8 16:12
 */
@FeignClient(name = "tutor", url = "${tutor.url:https://api.leke.cn/gateway}")
public interface TutorFeignApi {
    @ApiOperation(value = "通过健康医生添加学生", httpMethod = "POST")
    @PostMapping(value = "/tutor/third/health/pscHealth/addStudentWithDoctor.htm")
    Result<Void> addStudentWithDoctor(@RequestBody AddStudentWithDoctorRequest addStudentWithDoctorRequest);
}
