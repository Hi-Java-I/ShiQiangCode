package com.drstrong.health.uaa.service.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.uaa.domain.DaDoctorAssistant;
import com.drstrong.health.uaa.mapper.DaDoctorAssistantMapper;
import com.drstrong.health.uaa.service.IDaDoctorAssistantService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 医生助手信息表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
@Service
public class DaDoctorAssistantServiceImpl extends ServiceImpl<DaDoctorAssistantMapper, DaDoctorAssistant> implements IDaDoctorAssistantService {

    @Override
    public DaDoctorAssistant selectByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException("erpId不能为空！");
        return getBaseMapper().selectByErpId(erpId);
    }
}
