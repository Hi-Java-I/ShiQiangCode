package com.drstrong.health.user.service.ucenter.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.user.entity.UcCancelLogEntity;
import com.drstrong.health.user.dao.UcCancelLogDao;
import com.drstrong.health.user.service.ucenter.IUcCancelLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户注销日志表-临时注销方案，适配注销需要恢复数据 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-12-22
 */
@Service
@Slf4j
public class UcCancelLogServiceImpl extends ServiceImpl<UcCancelLogDao, UcCancelLogEntity> implements IUcCancelLogService {

    @Override
    public UcCancelLogEntity selectByUcUserId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        return getBaseMapper().selectByUcUserId(ucUserId);
    }
}
