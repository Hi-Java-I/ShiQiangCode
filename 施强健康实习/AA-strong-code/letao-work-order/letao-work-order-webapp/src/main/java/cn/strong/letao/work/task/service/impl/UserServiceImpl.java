package cn.strong.letao.work.task.service.impl;

import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.task.service.IUserService;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.org.client.OrgClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author szz
 * @date 2023/6/8 17:59
 */
@Service
public class UserServiceImpl implements IUserService {
    @Resource
    private OrgClient orgClient;

    @Override
    public Long getUserCurrentOrgRootId(BaseUserInfo baseUserInfo) {
        Asserts.notNull(baseUserInfo.getUserId(),"用户Id为空");
        return orgClient.getCurrentRootId(baseUserInfo.getUserId()).getData();
    }
}
