package com.naiterui.ehp.bs.cms.modules.active.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.active.entity.UserActive;

/**
 * @author zws
 */
public interface UserActiveService extends IService<UserActive> {

    public void getUserActiveByActive(UserActive userActive);
}
