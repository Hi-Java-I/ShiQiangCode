package com.drstrong.health.third.party.his.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * user 服务的 feign 接口,第一期为了兼容蓝绿发布测试
 *
 * @author liuqiuyi
 * @date 2023/2/16 17:41
 */
//@FeignClient(name = ServiceNameConstants.HEALTH_USER, url = "${user.gateway.url}", configuration = RouteFeignHeaderConfig.class)
@FeignClient(name = ServiceNameConstants.HEALTH_USER)
public interface InnerPatientRemoteFeign {

//	@Route(callbackType = RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_ACCOUNT)
	@PostMapping("/inner/user/patient/selectByIdCardUnEncrypt")
	Result<PatientIdCardVO> selectByIdCardUnEncrypt(@RequestBody RouteCallbackRequest<String> routeCallbackRequest);
}
