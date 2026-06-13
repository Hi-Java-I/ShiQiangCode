package com.naiterui.ehp.bs.recommend.remote;


import com.naiterui.ehp.bp.bo.recommend.RecomInvalidResultBO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.naiterui.ehp.bp.bo.im.HealthPresciptionSendBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bs.recommend.vo.dto.IMSendResultDTO;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * im消息服务调用
 */
@FeignClient(name = "ai", url = "${ehp.domain.ai}", configuration = FeignConfiguration.class)
public interface ImFeignClient {

    @PostMapping("/inner/sendHealthPrescription")
    IMSendResultDTO sendHealthPrescription(@RequestBody HealthPresciptionSendBO sendBO);

    /**
     * 作废消息中推荐状态
     * @param patientId
     * @param doctorId
     * @param messageId
     * @return
     */
    @PostMapping("inner/recom/invalid")
    RecomInvalidResultBO invalidRecomByMessageId(@RequestParam("patientId") Long patientId,
                                                 @RequestParam("doctorId") Long doctorId,
                                                 @RequestParam("messageId") String messageId);
}
