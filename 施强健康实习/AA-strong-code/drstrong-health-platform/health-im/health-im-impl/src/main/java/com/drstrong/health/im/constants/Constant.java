package com.drstrong.health.im.constants;

public interface Constant {

    /**
     * 1 医生，0患者，6 bd， 7 医助
     */
    interface IDENTITY_TYPE{
        /**
         * 患者
         */
        int PATIENT = 0;
        /**
         * 医生
         */
        int DOCTOR = 1;
        /**
         * bd
         */
        int BD = 6;
        /**
         * 医助
         */
        int DA = 7;
        /**
         * 医生辅助号
         */
        int DH = 8;
    }

    /**
     * 环信用户类型前缀
     */
    interface EM_USER_TYPE_PREFIX{
        /**
         * 患者
         */
        String PATIENT = "p";
        /**
         * 医生
         */
        String DOCTOR = "d";
        /**
         * 医助
         */
        String ASSISTANT = "a";
    }

    /**
     * 环信聊天类型
     */
    interface EM_CHAT_TYPE{

        /**
         * 单聊
         */
        String USER = "users";

        /**
         * 群聊
         */
        String GROUP = "chatgroups";

        /**
         * 聊天室
         */
        String CHATROOM = "chatrooms";
    }

    /**
     * 群事件类型：1创建群，2申请入群，3同意入群，4拒绝入群，5移除群，6主动退群，7解散群
     */
    interface GROUP_EVENT_TYPE{

        /**
         * 1创建群
         */
        Integer CREATE = 1;

        /**
         * 2申请入群
         */
        Integer APPLY = 2;

        /**
         * 3同意入群
         */
        Integer AGREE = 3;

        /**
         * 4拒绝入群
         */
        Integer REFUSE = 4;

        /**
         * 5移除群
         */
        Integer REMOVE_MEMBER = 5;
        /**
         * 6主动退群
         */
        Integer EXIT_GROUP = 6;
        /**
         * 7解散群
         */
        Integer DISMISS = 7;
        /**
         * 8设置管理员
         */
        Integer ADD_ADMIN = 8;
        /**
         * 9取消管理员
         */
        Integer CANCEL_ADMIN = 9;


        /**
         * 10 管理员移除群
         */
        Integer ADMIN_REMOVE_MEMBER = 10;

        /**
         * 被群主移除群
         */
        Integer BE_REMOVED_BY_OWNER = 11;

        /**
         * 被管理员移除群
         */
        Integer BE_REMOVED_BY_ADMIN = 12;
    }

    /**
     * 群类型
     */
    interface GROUP_TYPE{
        /**
         * 医患群
         */
        int DOCTOR_TO_PATIENT = 0;
        /**
         * 医生团队群
         */
        int DOCTOR_TO_DOCTOR = 1;

        /**
         * 患者医助群
         */
        int PATIENT_TO_DA = 2;

        /**
         * 导诊导医群
         */
        int PATIENT_TO_PLATFORM = 3;

        /**
         * 医生私聊群
         */
        int DOCTOR_TO_DA = 4;
    }

    /**
     * 群通知状态
     */
    interface GROUP_NOTICE_STATUS{
        /**
         * 无
         */
        Integer NO_STATUS = 0;
        /**
         * 待处理
         */
        Integer TO_BE_HANDLED = 1;
        /**
         * 同意
         */
        Integer AGREED = 2;
        /**
         * 拒绝
         */
        Integer REFUSED = 3;
        /**
         * 超时未处理
         */
        Integer TIMEOUT = 4;
    }

    /**
     * 群通知内容
     */
    interface GROUP_NOTICE_CONTENT{
        /**
         * 医生申请加入团队【群成员】
         */
        String APPLY_JOIN_GROUP_FOR_DOCTOR = "%s医生申请加入您的团队";
        /**
         * 医助申请加入团队【群成员】
         */
        String APPLY_JOIN_GROUP_FOR_ASSISTANT = "医助%s申请加入您的团队";
        /**
         * 医生申请加入团队【群成员】【管理员】
         */
        String APPLY_JOIN_GROUP_FOR_DOCTOR_ADMIN = "%s医生申请加入%s的团队";
        /**
         * 医助申请加入团队【群成员】【管理员】
         */
        String APPLY_JOIN_GROUP_FOR_ASSISTANT_ADMIN = "医助%s申请加入%s的团队";

        /**
         * 同意入群【群成员】
         */
        String AGREED = "%s的团队同意了您的入团申请";
        /**
         * 拒绝入群【群成员】
         */
        String AGREED_NEW = "%s同意了您的入团申请";
        /**
         * 拒绝入群【群成员】
         */
        String REFUSE = "%s的团队拒绝了您的入团申请";

        String REFUSE_NEW = "%s拒绝了您的入团申请";

        /**
         * 医生主动退群【群主】
         */
        String EXIT_GROUP_FOR_DOCOTR = "%s医生退出了您的团队";

        /**
         * 医助主动退群【群主】
         */
        String EXIT_GROUP_FOR_ASSISTANT = "医助%s退出了您的团队";

        /**
         * 群主移除群成员【群成员】
         */
        String REMOVE_MEMBER = "您已被%s移除了%s的团队";

        String REMOVE_MEMBER_NEW = "您已被%s移除了%s的团队";

        String ADMIN_REMOVE_MEMBER = "您已被管理员移除了%s的团队";

        String DOCTOR_BE_REMOVED = "%s医生已被%s移除了%s的团队";

        String ASSISTANT_BE_REMOVED = "医助%s已被%s移除了%s的团队";

        /**
         * 群主解散群【所有群成员】
         */
        String DISMISS_GROUP = "%s的团队已经被解散,您已被移除";
        String BD_DISMISS_GROUP = "【%s】已经被解散，您已被移除";

        /**
         * 管理员超时未处理通知
         */
        String OVERTIME_NOT_HANDLE = "您发送给%s医生团队的入团申请已过期，请重新申请";


        //销售端通知
        /**
         * 成员退团
         */
        String BD_MEMBER_EXIT = "%s已退出团队【%s】";

        String BD_MEMBER_BE_EXITED = "您已被%s移除了【%s】";

        String BD_DOCTOR_MEMBER_EXIT = "%s医生已退出了【%s】";
        String BD_ASSISTANT_MEMBER_EXIT = "医助%s已退出了【%s】";

        /**
         * 成员被移除
         */
        String BD_MEMBER_BE_REMOVED = "%s医生已将%s移除团队【%s】";


        /**
         * 同意入团
         */
        String BD_AGREED = "【%s】同意了您的入团申请";

        String BD_REFUSE = "【%s】拒绝了您的入团申请";

        /**
         * 成员申请入团
         */
        String BD_DOCTOR_APPLY = "%s医生申请加入【%s】，请你审批，点击立即处理";
        String BD_ASSISTANT_APPLY = "医助%s申请加入【%s】，请你审批，点击立即处理";


        String SET_ADMIN = "您已被设为团队管理员";
        String CANCLE_ADMIN = "您已被取消团队管理员";

        String BD_BE_REMOVE = "%s医生已被%s移除了【%s】";

    }

    /**
     * 群消息内容
     */
    interface GROUP_MSG_CONTENT{

        /**
         * 同意入群
         */
        String AGREED_DOCTOR = "%s同意了%s医生加入了团队";
        String AGREED_ASSISTANT = "%s同意了医助%s加入了团队";

        /**
         * 主动退群
         */
        String EXIT_GROUP_DOCTOR = "%s医生退出了团队";
        String EXIT_GROUP_ASSISTANT = "医助%s退出了团队";

        /**
         * 群主移除群成员
         */
        String REMOVE_MEMBER_DOCTOR = "%s医生被%s移出了团队";
        String REMOVE_MEMBER_ASSISTANT = "医助%s被%s移出了团队";


        /**
         * 设置管理员
         */
        String ADD_MANAGER_ASSISTANT = "医助%s被设为团队管理员";
        String ADD_MANAGER_DOCTOR = "%s医生被设为团队管理员";
        String CANCEL_MANAGER_ASSISTANT = "医助%s被取消团队管理员";
        String CANCEL_MANAGER_DOCTOR = "%s医生被取消团队管理员";


    }
    /**
     * 透传消息内容
     */
    interface GROUP_CMD_MSG_CONTENT{

        /**
         * 群主移出群成员
         */
        String CMD_REMOVE_MEMBER = "您已被%s移除了%s的团队";

        String CMD_REMOVE_MEMBER_NEW = "您已被%s移除了%s";

        /**
         * 群主解散群【所有群成员】
         */
        String CMD_DISMISS_GROUP = "%s的团队已经被解散,您已经被移除";

    }
    /**
     * 群角色
     */
    interface GROUP_ROLE{

        /**
         * 成员
         */
        int MEMBER = 1;

        /**
         * 管理员
         */
        int ADMIN = 2;

        /**
         * 群主
         */
        int OWNER = 3;
    }
    /**
     * 群通知已读，未读
     */
    interface READ_STATUS{

        /**
         * 未读
         */
        int UNREAD = 0;

        /**
         * 已读
         */
        int READ = 1;
    }

    /**
     * 通知来源：1成员，2管理员或群主
     */
    interface GroupNoticeSource{

        /**
         * 1成员
         */
        int MEMBER = 1;

        /**
         * 2管理员或群主
         */
        int ADMIN_OR_OWNER = 2;
    }

}
