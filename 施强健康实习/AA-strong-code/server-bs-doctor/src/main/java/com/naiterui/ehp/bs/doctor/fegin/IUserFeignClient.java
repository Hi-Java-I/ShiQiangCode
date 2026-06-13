package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.vo.ThirdPartyUserStatusVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/7 10:57
 * @ClassName: IUserFeignClient
 * @Description : user服务远程接口
 */
@FeignClient(name = ServiceNameConstants.HEALTH_USER)
public interface IUserFeignClient {

    @GetMapping("/inner/third/party/queryUserStatusByPhone")
    @ApiOperation("根据电话查询三方回调医生注册/审核信息")
    Result<List<ThirdPartyUserStatusVO>> queryUserStatusByPhone(@RequestParam("phone") String phone);

    @GetMapping(value = "/activity/scale-record/get-by-id")
    @ApiOperation(value = "根据id查询活动量表推送记录", notes = "根据id查询活动量表推送记录", httpMethod = "GET")
    Result<ActivityRecordResponse> getRecordById(@RequestParam("id") Long id);
}
