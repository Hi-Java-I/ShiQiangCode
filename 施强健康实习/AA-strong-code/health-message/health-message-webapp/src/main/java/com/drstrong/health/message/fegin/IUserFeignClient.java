package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Auther: yaofeng
 * @Date: 2024/9/30 15:16
 * @Description:
 */
@FeignClient(name = ServiceNameConstants.HEALTH_USER)
public interface IUserFeignClient {

    /**
     * 根据医生用户中心ID获取绑定BD信息
     * @param ucDoctorIds 医生用户中心Id
     * @return
     */
    @GetMapping("/user/select-bd-by-doctorIds")
    Result<List<BsUserInfoVO>> selectBDByDoctorIds(@RequestBody List<Long> ucDoctorIds );

    /**
     * 批量根据用户中心id获取用户信息
     */
    @GetMapping("/user/getUcUserInfoByIds")
    Result<List<SimpleUcUserVO>> getUcUserInfoByIds(@RequestParam("ids") List<Long> ids);
}
