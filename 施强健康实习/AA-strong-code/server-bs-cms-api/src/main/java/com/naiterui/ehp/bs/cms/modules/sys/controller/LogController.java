package com.naiterui.ehp.bs.cms.modules.sys.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Log;
import com.naiterui.ehp.bs.cms.modules.sys.service.ILogService;

import io.swagger.annotations.Api;

/**
 * 系统日志
 */
@Validated
@Api(tags = "系统日志")
@RestController
@RequestMapping("/sys/log")
public class LogController {

    @Autowired
    private ILogService logService;

    /**
     * 列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'sys:log:list')")
    public ResponseEntity<PageVO<Log>> list(PageParamsVO pageParamsVO, Log log) {
        PageVO<Log> page = this.logService.queryPage(pageParamsVO, log);
        return ResponseEntity.ok(page);
    }

}
