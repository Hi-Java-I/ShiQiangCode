package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.TreasurerFacade;
import com.drstrong.health.user.service.treasurer.ITreasurerService;
import com.drstrong.health.user.vo.treaturer.TreasurerVO;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * huangpeng
 * 2023/7/27 17:07
 */
@RequestMapping("/user/treasurer")
@RestController
public class TreasurerController implements TreasurerFacade {

    @Resource
    private ITreasurerService treasurerService;

    @Override
    public Result<Void> add(String erpId, Integer accountStatus) {
        return treasurerService.add(erpId, accountStatus);
    }

    @Override
    public Result<TreasurerVO> selectByErpId(String erpId) {
        return Result.success(BeanUtil.toBean(treasurerService.selectByErpId(erpId), TreasurerVO.class));
    }

    @Override
    public Result<TreasurerVO> selectTreasurerUserInfo() {
        return Result.success(treasurerService.selectTreasurerUserInfo(UserUtil.getUserId()));
    }

    @Override
    public Result<TreasurerVO> selectTreasurerUserInfoByUcUserId(Long ucUserId) {
        return Result.success(treasurerService.selectTreasurerUserInfo(ucUserId));
    }

}
