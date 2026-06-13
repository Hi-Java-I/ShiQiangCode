package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.LeTaoUserFacade;
import com.drstrong.health.user.service.letao.ILeTaoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/user/letao")
public class LeTaoController implements LeTaoUserFacade {

    @Resource
    private ILeTaoService leTaoService;

    @Override
    public Result<Map<String, Long>> mapUserIdsByStaffList(List<String> erpIdList) {
        return Result.success(leTaoService.mapUserIdsByStaffList(erpIdList));
    }
}
