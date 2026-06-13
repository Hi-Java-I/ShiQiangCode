package com.naiterui.ehp.bs.recommend.constant;

import com.drstrong.health.common.enums.PrescriptionRelationBusinessTypeEnum;

import java.util.Arrays;
import java.util.List;

/**
 * @author liping
 * @since 2022/6/8
 */
public class PrescriptionConstant {

    /**
     * 常用方查询条件-新建
     */
    public static final int QUERY_TYPE_NEW = 1;

    /**
     * 常用方查询条件-推荐处方
     */
    public static final int QUERY_TYPE_PRESCRIPTION = 2;

    /**
     * 默认初始日期
     */
    public static final String PRES_INIT_TIME = "1970-01-01 00:00:00";

    /**
     * 推荐处方不包含协定方
     */
    public static final Integer NO_VALID_AGREEMENT = 0;
    /**
     * 推荐处方包含协定方
     */
    public static final Integer YES_VALID_AGREEMENT = 1;

    /**
     * 真实世界收集有效
     */
    public static final Integer REAL_WORLD_COLLECT_EFFECTIVE = 0;
    /**
     * 真实世界收集无效
     */
    public static final Integer REAL_WORLD_COLLECT_INVALID = 1;

    /**
     * 价格变更缓存时间 30天
     */
    public static final Long PRICE_CHANGE_CACHE_TIME = 2592000L;

    public static final String PRESCRIPTION_SKU_DOWN_MSG = "%s药材已下架,若仍需上架，请单独操作";

    public static final String PRESCRIPTION_SKU_OUT_OF_STOCK_MSG = "%s药材库存不足,若仍需上架，请单独操作";

    public static final String PRESCRIPTION_NO_POLICY_MSG = "政策未维护，无法使用";

    public static final String PRESCRIPTION_INVALID_MSG = "协定方已失效，无法使用";

    public static final String REMOVE_FROM_SHELVES_DESC = "已下架";

    public static final String INVALID_DESC = "已失效";

    public static final String NOT_USED = "未使用";

    public static final String INSUFFICIENT_INVENTORY_DESC = "库存不足";

    public static final String PACKAGE_ENDED_DESC = "已结束";

    public static final String NO_TABOOS = "无禁忌";

    public static final String SEMICOLON = "；";

    public static final Integer YES_SEND_STATE = 1;

    public static final String  PRESCRIPTION_PARAM_AUDIT_CACHE_KEY = "prescription_param_audit_cache_%s";

    /**
     * 协定方联合用药类型
     */
    public static final List<Integer> PRESCRIPTION_UNION_USE_DRUG_TYPE = Arrays.asList(
            PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue(),
            PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue(),
            PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue(),
            PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()
    );

}
