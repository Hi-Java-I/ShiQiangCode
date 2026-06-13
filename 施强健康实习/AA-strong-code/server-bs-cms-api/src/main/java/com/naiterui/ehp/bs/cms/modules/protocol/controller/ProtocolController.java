package com.naiterui.ehp.bs.cms.modules.protocol.controller;

import com.drstrong.health.cooperation.hospital.model.response.ProtocolVo;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.protocol.service.ProtocolService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zxr
 */
@Slf4j
@Validated
@Api(tags = "用户协议")
@RestController
@RequestMapping("/auth/protocol")
public class ProtocolController {

    @Resource
    private ProtocolService protocolService;

    /**
     * @param userId
     * @return
     */
    @SysLog("根据用户ID查询用户协议")
    @GetMapping ("/query/record")
    @ApiOperation("根据用户ID查询用户协议")
    @PreAuthorize("hasPermission(authenticated,'protocol:query:record')")
    public ResponseEntity<List<ProtocolVo>> getProtocol(@Valid @NotNull(message = "搜索用户ID不能为空") Long userId){
        List<ProtocolVo> protocolVo = protocolService.getProtocol(userId);
        return ResponseEntity.ok(protocolVo);
    }



}
