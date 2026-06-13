package com.drstrong.health.uaa.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.api.InitDataFacade;
import com.drstrong.health.uaa.domain.UcPostInfo;
import com.drstrong.health.uaa.dto.request.init.UcPostInfoDTO;
import com.drstrong.health.uaa.service.IInitDataService;
import com.drstrong.health.uaa.service.IUcPostInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;

@ApiIgnore
@RestController
@RequestMapping("/uaa/init")
@Slf4j
public class InitDataController implements InitDataFacade {

    @Resource
    private IInitDataService iInitDataService;
    @Resource
    private IUcPostInfoService ucPostInfoService;


    @RequestMapping("/assistant-company")
    public Result<Void> initAssistantCompany() {
        long start = System.currentTimeMillis();
        iInitDataService.initAssistantCompany();
        log.info("[初始化销售端角色]共计耗时：{}秒", (System.currentTimeMillis() - start) /1000);
        return Result.success();
    }

    @RequestMapping("/assistant-role")
    public Result<Void> initAssistantRole() {
        long start = System.currentTimeMillis();
        iInitDataService.initAssistantRole();
        log.info("[初始化销售端角色]共计耗时：{}秒", (System.currentTimeMillis() - start) /1000);
        return Result.success();
    }

    @RequestMapping("/assistant-permission")
    public Result<List<String>> initAssistantPermission() {
        List<String>stringList=  ucPostInfoService.initAssistantPermission();
        return Result.success(stringList);
    }

    @Override
    public void generatePostInfoAndBindRole(UcPostInfoDTO ucPostInfoDTO) {
        ucPostInfoService.generatePostInfoAndBindRole(ucPostInfoDTO.getUcUserId(), BeanUtil.toBean(ucPostInfoDTO, UcPostInfo.class));
    }
}
