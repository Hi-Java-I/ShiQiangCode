package com.naiterui.ehp.bs.cms.modules.security;

import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;

import java.io.Serializable;
import java.util.Set;

/**
 * <pre>
 *     页面判断是否有权限 控制按钮级别
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/3/8 下午1:47
 * @since 1.0.0
 */
@Configuration
public class SysPermissionEvaluator implements PermissionEvaluator {

    @Autowired
    private IUserService userService;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        // 管理员不限制权限，直接放行
        if (UserUtils.isAdmin()) {
            return true;
        }
        Set<String> hasPermission = this.userService.getPermission(UserUtils.getUser().getId());
        String judgePermission = permission.toString();
        String[] split = judgePermission.split(",");
        for(int i=0;i<split.length;i++){
            if(hasPermission.contains(permission)){
                return Boolean.TRUE;
            }
        }
        return false;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType,
                                 Object permission) {
        return false;
    }
}
