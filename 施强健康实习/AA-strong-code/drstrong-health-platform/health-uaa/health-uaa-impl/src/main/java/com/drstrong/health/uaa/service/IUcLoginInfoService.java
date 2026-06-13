package com.drstrong.health.uaa.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.uaa.domain.UcLoginInfo;
import com.drstrong.health.uaa.domain.login.Login;

/**
 * <p>
 * 系统访问记录 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-01
 */
public interface IUcLoginInfoService extends IService<UcLoginInfo> {
    Boolean asyncSave(UcLoginInfo ucLoginInfo);

    Boolean asyncSave(Long ucUserId, Login login);
}
