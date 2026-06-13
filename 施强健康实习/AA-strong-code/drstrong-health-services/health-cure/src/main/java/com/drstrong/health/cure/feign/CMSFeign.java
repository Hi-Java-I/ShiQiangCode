package com.drstrong.health.cure.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author liping
 * @since 2022/7/4
 */
@FeignClient(name = ServiceNameConstants.CMS)
public interface CMSFeign {

    @GetMapping("inner/bigData/getDoctorAssistantServiceCnt")
    Result<Integer> getDoctorAssistantServiceCnt(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                 @RequestParam("dateStr") String dateStr);
    /**
     * 获取医生月销售积分
     *
     * @param doctorId   医生非用户中心id
     * @param dateStr    年月字符串，yyyy-MM
     * @return {@link Result}<{@link Long}>
     */
    @GetMapping("inner/bigData/getDoctorMonthSaleScore")
    Result<Long> getDoctorMonthSaleScore(@RequestParam("doctorId") Long doctorId,
                                         @RequestParam("dateStr") String dateStr);
}
