package com.naiterui.ehp.bs.recommend.constant;

/**
 * @Author zhangzhenwu
 * @Create 2025/02/18
 * @ClassName: PrescriptionEventRecordConstant
 * @Description : 开方埋点相关的常量值
 */
public class PrescriptionEventRecordConstant {

    //包含推荐(组合方)
    public static final Integer YES_CONTAIN_RECOMMEND = 1;

    //不包含推荐(组合方)
    public static final Integer NO_CONTAIN_RECOMMEND = 0;

    //系统推荐组合方
    public static final Integer YES_SYSTEM_RECOMMEND = 1;

    //系统未推荐组合方
    public static final Integer NO_SYSTEM_RECOMMEND = 0;

    //默认修改状态
    public static final Integer DEFAULT_MODIFY = 0;

    //未修改
    public static final Integer NO_MODIFY = 1;

    //修改
    public static final Integer YES_MODIFY = 2;

    public static final Integer NO_SELECT_RECOMMEND = 0;

    public static final Integer YES_SELECT_RECOMMEND = 1;

    //单开健康用品入口
    public static final Integer SINGLE_HEALTH_PRE_ENTRANCE = 1;

    //联合开方入口
    public static final Integer UNION_HEALTH_PRE_ENTRANCE = 2;
}
