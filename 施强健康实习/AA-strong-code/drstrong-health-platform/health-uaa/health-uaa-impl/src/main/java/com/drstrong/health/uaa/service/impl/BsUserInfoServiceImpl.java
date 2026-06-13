package com.drstrong.health.uaa.service.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.uaa.domain.BsUserInfo;
import com.drstrong.health.uaa.mapper.BsUserInfoMapper;
import com.drstrong.health.uaa.service.IBsUserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 医药代表-基础信息 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
@Service
public class BsUserInfoServiceImpl extends ServiceImpl<BsUserInfoMapper, BsUserInfo> implements IBsUserInfoService {

    @Override
    public Boolean isResignedByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return YesNoEnum.isYes(getBaseMapper().selectAccountStatusByErpId(erpId));
    }

    @Override
    public BsUserInfo selectUcUserByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectUcUserByErpId(erpId);
    }

    @Override
    public Integer updateCompanyIdById(Long id, Long companyId) {
        Ensure.that(id).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().updateCompanyIdById(id, companyId);
    }
}
