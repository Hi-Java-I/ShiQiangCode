package com.naiterui.ehp.bs.recommend.constant;

/**
 * @Author Zan
 * @Create 2024/12/31 14:25
 * @ClassName: CombinationPrescriptionConstant
 * @Description : 组合方相关的常量值
 */
public class CombinationPrescriptionConstant {

    public static final Integer MAX_DIAGNOSIS = 1000;

    public static final Integer MAX_CHINESE_DIAGNOSIS = 10;

    public static final Integer MIN_SORT = 1;

    public static final Integer MAX_SORT = 100000000;

    public static final Integer MAX_NAME_LENGTH = 20;

    public static final Integer MAX_SINGLE_TREATMENT_DAYS = 1000;

    public static final Integer MIN_SINGLE_TREATMENT_DAYS = 1;

    public static final Integer MAX_RECOMMEND_TREATMENT = 100;

    public static final Integer MIN_RECOMMEND_TREATMENT = 1;

    public static final Integer MAX_COMBINATION_PRESCRIPTION_SIZE = 20;

    public static final Integer MAX_MEDICATION_SIZE = 15;

    // 西医诊断
    public static final int DIAGNOSIS = 1;

    // 中医证型
    public static final int CHINESE_DIAGNOSIS = 2;

    public static final String STOCK_TIPS_ERROR = "无库存"; // 健康用品 xxx 无库存

    public static final String STOCK_NOT_ENOUGH_TIPS_ERROR = "库存不足";

    public static final String SKU_STATUS_TIPS_ERROR = "已下架"; // 西/中成药 xxx 已下架

    public static final String PRESCRIPTION_TIPS_ERROR = "协定方失效/协定方未使用/协定方审核未通过";

    public static final String UPDATE_USED = "修改状态“使用中”，不能修改";

    public static final String UPDATE_UN_USED = "修改状态“未使用”，不能修改";

}
