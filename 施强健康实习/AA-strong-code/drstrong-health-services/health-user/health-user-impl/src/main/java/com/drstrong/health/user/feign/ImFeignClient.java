package com.drstrong.health.user.feign;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.constants.ServiceConstant;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author: zkp
 * @date: 2021/9/7
 */

//@FeignClient(name = ServiceConstant.IM_SERVICE, path = "/message")
@FeignClient(value = ServiceConstant.IM_SERVICE, url = "http://127.0.0.1:8888", path = "/message")
// TODO IM服务未上nacos后续直接引入api包
public interface ImFeignClient {


    /**
     * 发送自定义消息：主要用于调用者发送消息时，明确知道环信群组id的情况
     * @param customMessageDTO
     * @return 消息id
     */
    @PostMapping(value = "/messages/send-msg-with-group")
    CommonResponse<MsgVO> sendCustomMessageWithGroup(@RequestBody CustomMessageDTO customMessageDTO);

    /**
     * 发送自定义消息：主要用于调用者发送消息时，不知道群组id，但是知道医生和患者的id的情况
     * @param customMessageDTO
     * @return 消息id
     */
    @PostMapping(value = "/messages/send-msg-with-pd")
    CommonResponse<MsgVO> sendCustomMessageWithPatientDoctor(@RequestBody CustomMessagePatientDoctorDTO customMessageDTO);


}
