package com.naiterui.ehp.bs.doctor.fegin;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.vo.doctor.DaContactInformationVO;
import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/8/26
 * @Description:
 */
//@FeignClient(name = "health-assistant", url = "${ehp.domain.asd}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.ASSISTANT, configuration = FeignConfiguration.class)
public interface AssistantFeginApClient {
    /**
     * 获取医生授权医助
     * @param doctorId
     * @return
     */
    @PostMapping("/inner/assistant/getAuthorizeAssistantInfo")
    GroupMembers getAuthorizeAssistantInfo(@RequestParam("doctorId") Long doctorId);
    
    /**
     * 获取医生医助（不关心是否医助被授权）
     * @param doctorId
     * @return
     */
    @PostMapping("/inner/assistant/getAuthorizeAssistantInfoWithoutStatus")
    GroupMembers getAuthorizeAssistantInfoWithoutStatus(@RequestParam("doctorId") Long doctorId);
    
    /**
     * 批量获取医生授权医助
     * @param doctorId
     * @return
     */
    @PostMapping("/inner/assistant/getAuthorizeAssistantInfos")
    List<GroupMembers> getAuthorizeAssistantInfos(@RequestBody List<Long> doctorId);

}