package com.drstrong.health.user.service.ucenter;

import com.drstrong.health.user.entity.UcCancelLogEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户注销日志表-临时注销方案，适配注销需要恢复数据 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-12-22
 */
public interface IUcCancelLogService extends IService<UcCancelLogEntity> {
    UcCancelLogEntity selectByUcUserId(Long ucUserId);
}
