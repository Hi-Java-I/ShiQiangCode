package com.naiterui.ehp.bs.cms.modules.represent.feign;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.represent.vo.NoticeVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

//@FeignClient(name = "ad", url = "${ehp.domain.ad}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface IAssistantFeignClient {

    /**
     * 审批 回调
     * @param noticeVO
     * @return
     */
    @PostMapping("/inner/assistant/approveCallback")
    ResponseVO<Void> approveCallback( @RequestBody NoticeVO noticeVO) throws BusinessException;

    /**
     * 管理员处理意向医生
     */
    @GetMapping("/doctor/center/handleIntendedDoctorForManager")
    ResponseVO<Void> handleIntendedDoctorForManager(@RequestParam("doctorId") Long doctorId, @RequestParam("cooperationStatus") Integer cooperationStatus);



}
