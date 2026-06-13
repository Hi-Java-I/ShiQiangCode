package cn.strong.letao.work.task.utils;

import cn.strong.common.utils.Asserts;
import cn.strong.letao.org.center.constants.IdentifyCodeEnum;
import cn.strong.org.client.context.OrgCenterContext;
import cn.strong.org.model.domain.DefaultOrgAndRoleUser;
import cn.strong.org.model.domain.IdentifyModel;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Optional;

/**
 * @author Mars
 * @date 2023/5/9 11:13
 */
public class UserUtil {

    private UserUtil() {}

    public static Long getOrgRootId() {
        DefaultOrgAndRoleUser defaultOrgAndRoleUser = OrgCenterContext.getRequest();
        Asserts.notNull(defaultOrgAndRoleUser, "用户未登录！");
        return defaultOrgAndRoleUser.getOrgRootId();
    }

    public static String getIdentifyLableCode() {
        DefaultOrgAndRoleUser defaultOrgAndRoleUser = OrgCenterContext.getRequest();
        Asserts.notNull(defaultOrgAndRoleUser, "用户未登录！");
        return Optional.ofNullable(defaultOrgAndRoleUser.getIdentifyModel())
                .map(IdentifyModel::getIdentifyLableCode)
                .orElse(null);
    }

    public static boolean isParentOrStudent() {
        String identifyLabelCode = getIdentifyLableCode();
        if (StringUtils.isBlank(identifyLabelCode)) {
            return false;
        }
        return StringUtils.equalsAny(identifyLabelCode, IdentifyCodeEnum.STUDENT.getCode(), IdentifyCodeEnum.PARENT.getCode());
    }

}
