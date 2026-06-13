package com.naiterui.ehp.bs.patient.controller.inner;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.service.InnerService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/8/25
 * @Description:
 */
@Slf4j
@Validated
@RestController
@RequestMapping("inner/assistant")
public class InnerController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InnerController.class);
    
    @Autowired
    private InnerService innerService;

    @PostMapping(value = "getAuthorizeAssistantInfo")
    public ResponseVO<GroupMembers> getAuthorizeAssistantInfo(Long doctorId) {
        LOGGER.info("根据医生获取授权医助信息 doctorId：{}", doctorId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS,innerService.getAuthorizeAssistantInfo(doctorId));
    }
    
    @PostMapping(value = "getAuthorizeAssistantInfos")
    public ResponseVO<List<GroupMembers>> getAuthorizeAssistantInfos(@RequestBody List<Long> doctorIds) {
        LOGGER.info("根据医生获取授权医助信息 doctorId：{}", JSON.toJSONString(doctorIds));
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS,innerService.getAuthorizeAssistantInfos(doctorIds));
    }

    @PostMapping(value = "getAuthorizeAssistantInfoWithoutStatus")
    public ResponseVO<GroupMembers> getAuthorizeAssistantInfoWithoutStatus(Long doctorId) {
        LOGGER.info("根据医生获取授权医助信息不包含状态 doctorId：{}", doctorId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS,innerService.getAuthorizeAssistantInfoWithoutStatus(doctorId));
    }

}