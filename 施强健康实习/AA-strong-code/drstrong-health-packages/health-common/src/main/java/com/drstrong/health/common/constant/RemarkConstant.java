package com.drstrong.health.common.constant;

/**
 * @author liping
 * @since 2022/8/9
 * 备注相关常量
 */
public class RemarkConstant {

    /**
     * 备注人类别：1-BD，2-协同备注BD/健管,3-辅助账号
     */
    public static final int REMARK_PERSON_TYPE_BD = 1;

    public static final int REMARK_PERSON_TYPE_BD_AND_DA = 2;

    public static final int REMARK_PERSON_TYPE_DOCTOR_HELPER = 3;

    /**
     * 被备注内容类别：1-名称，2-其他，3-协同备注名称
     */
    public static final int BE_REMARK_TYPE_NAME = 1;

    public static final int BE_REMARK_TYPE_OTHER = 2;

    public static final int BE_REMARK_TYPE_TOGETHER = 3;

    /**
     * 被备注人类别：1-患者，2-医生
     */
    public static final int BE_REMARK_PERSON_TYPE_PATIENT = 1;

    public static final int BE_REMARK_PERSON_TYPE_DOCTOR = 2;

    /**
     * 删除标记：0-正常，1-删除
     */
    public static final int NOT_DEL_FLAG = 0;

    public static final int DEL_FLAG = 1;

    /**
     * 操作：1-删除，2-修改
     */
    public static final int OPERATE_DELETE = 1;

    public static final int OPERATE_UPDATE = 2;

    /**
     * 备注名字符串最大长度为10，备注内容最大为20，协同备注最大为50
     */
    public static final int NAME_MAX_SIZE = 10;

    public static final int CONTENT_MAX_SIZE = 20;

    public static final int TOGETHER_MAX_SIZE = 50;

}
