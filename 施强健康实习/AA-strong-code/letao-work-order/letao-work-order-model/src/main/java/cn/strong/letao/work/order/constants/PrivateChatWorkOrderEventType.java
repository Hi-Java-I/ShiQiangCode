package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 私聊工单事件--废弃
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 14:40.
 */
@AllArgsConstructor
@Getter
@ConfigMappingName("私聊工单事件")
public enum PrivateChatWorkOrderEventType implements BaseCode<Integer, String> {
    /**
     *
     */
    @Deprecated
    BD_REPLY_MESSAGE_TIMEOUT(1, "BD回复患者私聊消息超时", "创建【BD回复工单】"),
    @Deprecated
    FINISH_WORK_ORDER(2, "BD完成【BD回复工单】或医助完成【医助跟进工单】", "BD完成【BD回复工单】：将【BD回复工单】状态改为【已完成】；医助完成【医助跟进工单】：如果存在【医助跟进工单】，将【医助跟进工单】状态改为【已作废】。将【医助跟进工单】状态改为【已完成】；如果存在【BD回复工单】，将【BD回复工单】状态改为【已作废"),
    @Deprecated
    BD_RESOLVE_WORK_ORDER_TIMEOUT(3, "BD处理【回复工单】超时", "创建【医助跟进工单】和【BD管理抄送工单】"),
    @Deprecated
    DA_FINISH_WORK_ORDER(4, "医助完成【医助跟进工单】", "将【医助跟进工单】状态改为【已完成】；如果存在【BD回复工单】，将【BD回复工单】状态改为【已作废】"),
    @Deprecated
    REMOVE_BD(5, "换绑BD", "如果存在【BD回复工单】，将【BD回复工单】状态改为【已作废】；如果不存在【医助跟进工单】，创建【医助跟进工单】"),

    BD_MANAGER_FINISH_WORK_ORDER(6, "BD管理员完成【BD管理抄送工单】", "将【BD管理抄送工单】状态改为【已完成】"),

    @Deprecated
    BIND_DA(7, "绑定医助", "【医助跟进工单】绑定医助"),
    ;


    private final Integer code;
    private final String name;
    private final String description;

}
