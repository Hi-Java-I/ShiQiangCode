package cn.strong.letao.work.task.service;

import cn.strong.model.auth.BaseUserInfo;

/**
 * 用户服务
 * @author szz
 * @date 2023/6/9 9:27
 */
public interface IUserService {

    Long getUserCurrentOrgRootId(BaseUserInfo baseUserInfo);
}
