package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

import static com.google.common.collect.Sets.newHashSet;

/**
 * 私聊工单角色
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:04.
 */
@Getter
@ConfigMappingName("私聊工单角色")
public enum PrivateChatWorkOrderRole implements BaseCode<Integer, String> {
    PATIENT(1, "患者"),
    BD(2, "BD", 1),
    DA(3, "医助", 3),
    BD_MANAGER(4, "BD管理员", 2),
    ;

    private final Integer code;
    private final String name;
    private Integer letaoUserRoleCode;

    PrivateChatWorkOrderRole(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    PrivateChatWorkOrderRole(Integer code, String name, Integer letaoUserRoleCode) {
        this.code = code;
        this.name = name;
        this.letaoUserRoleCode = letaoUserRoleCode;
    }

    private static final Set<PrivateChatWorkOrderRole> FINISH_ROLES = newHashSet(BD, DA);

    public static PrivateChatWorkOrderRole checkAndGetFinishRole(Integer code) {
        for (PrivateChatWorkOrderRole role : FINISH_ROLES) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return null;
    }
}
