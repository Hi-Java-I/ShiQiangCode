package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.recom.PatientDiagnosisInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * recommend服务调用
 *
 * @author zhangzhenwu@cnstrong.cn
 * @date 2021/12/29
 */
@FeignClient(name = ServiceNameConstants.RECOMMEND)
public interface IRecommendFeignClient {

    @GetMapping("inner/recommend/lastDiagnosisInfo/byUcPatientId")
    Result<PatientDiagnosisInfoVO> getLastPatientDiagnosisInfoByUcPatientId(@RequestParam("ucPatientId") Long ucPatientId);

}
