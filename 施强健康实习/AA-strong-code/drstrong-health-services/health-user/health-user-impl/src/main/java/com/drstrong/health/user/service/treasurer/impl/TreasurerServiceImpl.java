package com.drstrong.health.user.service.treasurer.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PlatformTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.user.domain.register.Register;
import com.drstrong.health.user.entity.TreasurerEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.dao.TreasurerDao;
import com.drstrong.health.user.service.register.IRegisterService;
import com.drstrong.health.user.service.treasurer.ITreasurerService;
import com.drstrong.health.user.vo.treaturer.TreasurerVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author andy
 * @CDate 2024/10/23
 */
@Service
@Slf4j
public class TreasurerServiceImpl extends ServiceImpl<TreasurerDao, TreasurerEntity> implements ITreasurerService {

    @Resource
    private IRegisterService registerService;

    @Resource
    private LoginFacade loginFacade;

    @Override
    public Result<Void> add(String erpId, Integer accountStatus) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException("erpId不能为空");
        TreasurerEntity treasurerEntity = getBaseMapper().selectByErpId(erpId);
        if (treasurerEntity != null) {
            return Result.failed("该ERP编号已存在账号");
        }
        Register request = new Register();
        request.setErpId(erpId);
        request.setAccountType(AccountTypeEnum.TREASURER.getValue());
        request.setPlatformType(PlatformTypeEnum.PC.getValue());
        Result<UcUserEntity> erp = registerService.registerByErp(request);
        if (erp.isSuccess()) {
            this.updateAccountStatus(erp.getData().getId(), accountStatus);
            return Result.success();
        } else {
            return Result.failed(erp.getMsg());
        }
    }

    @Override
    public Integer updateAccountStatus(Long ucUserId, Integer accountStatus) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("用户中心ID不能为空！");
        Ensure.that(accountStatus).isNotNull().orThrowBusinessException("账号状态不能为空！");

        Integer result = getBaseMapper().updateAccountStatus(ucUserId, accountStatus);
        if (AccountStatusEnum.isDisable(accountStatus)) {
            // 如果是禁用则踢出
            loginFacade.logoutById(AccountTypeEnum.TREASURER.getValue(), ucUserId);
        }
        return result;
    }

    @Override
    public TreasurerEntity selectByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException("erpId不能为空");
        return getBaseMapper().selectByErpId(erpId);
    }

    @Override
    public TreasurerVO selectTreasurerUserInfo(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("用户中心ID不能为空！");
        TreasurerEntity treasurer = getBaseMapper().selectByUcUserId(ucUserId);
        return BeanUtil.toBean(treasurer, TreasurerVO.class);
    }
}