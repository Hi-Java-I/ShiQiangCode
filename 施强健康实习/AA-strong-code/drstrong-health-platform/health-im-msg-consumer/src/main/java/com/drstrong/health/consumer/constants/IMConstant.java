package com.drstrong.health.consumer.constants;

public interface IMConstant {

    /**
     * 1 医生，0患者，6 bd， 7 医助
     */
    interface IDENTITY_TYPE {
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
    interface EM_USER_TYPE_PREFIX {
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
    interface EM_CHAT_TYPE {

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

        /**
         * 修改消息
         */
        String EDIT = "edit";
    }


    /**
     * 群类型
     */
    interface GROUP_TYPE {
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
     * 会话类型
     */
    interface GROUP_CHAT_TYPE {

        /**
         * 群聊回调包含了群组和聊天室的消息回调
         */
        String GROUP_CHAT = "groupchat";

        /**
         * 单聊回调
         */
        String CHAT = "chat";
    }


    interface CALLBACK_CHAT_TYPE {
        /**
         * 已读回执回调
         */
        String READ_ACK = "read_ack";
    }

}
