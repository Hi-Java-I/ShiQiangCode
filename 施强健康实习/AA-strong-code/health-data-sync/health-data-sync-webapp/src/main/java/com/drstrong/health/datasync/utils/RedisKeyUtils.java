package com.drstrong.health.datasync.utils;

import com.drstrong.health.order.constants.constant.OrderConstant;

/**
 * @author liuqiuyi
 * @date 2022/11/22 16:10
 */
public class RedisKeyUtils {

    public static final String MALL_WARE_LOCK_SUPPLIERSKU = "mall:ware:supplierSku:dataSync:";

    public static final String MALL_ORDER_LOCK = "mall:order:dataSync:";

    public static final String MALL_PRODUCT_LOCK = "mall:product:dataSync:";

    public static final String MALL_POSTSALE_ORDER_LOCK = "mall:postsale:dataSync:";

    public static final String MALL_POSTSALE_ORDER_RECORD_LOCK = "mall:postsale:record:dataSync:";

    public static final String MALL_POSTSALE_ORDER_FILE_LOCK = "mall:postsale:file:dataSync:";

    public static final String MALL_POSTSALE_ORDER_ITEM_LOCK = "mall:postsale:item:dataSync:";

    public static final String MALL_POSTSALE_ORDER_LOG_LOCK = "mall:postsale:log:dataSync:";

    public static final String UC_USER = "uc:user:";

    public static final String MALL_ORDER_LOCK_ORDER = MALL_ORDER_LOCK + "order";

    public static final String MALL_SKU_LOCK = MALL_PRODUCT_LOCK + "sku";

    public static final String MALL_ORDER_LOCK_ORDER_PRE = MALL_ORDER_LOCK + "pre";

    public static final String MALL_ORDER_LOCK_USER = MALL_ORDER_LOCK + "user";

    public static final String MALL_ORDER_LOCK_LOGISTICS = MALL_ORDER_LOCK + "logistics";

    public static final String MALL_ORDER_LOCK_ORDER_ITEM_PRE = MALL_ORDER_LOCK + "item:pre";

    public static final String MALL_ORDER_LOCK_ORDER_DEPT = MALL_ORDER_LOCK + "dept";

    public static final String MALL_ORDER_LOCK_ORDER_INVOICE = MALL_ORDER_LOCK + "invoice";

    public static final String UC_USER_UNION_ID = UC_USER + "union:id";

    public static final String HEALTH_MALL_ORDER = "health_mall_order";

    public static final String ORDER_SN = "order_sn";

    public static final Integer ORDER_SN_EXPIRE = 60 * 60 * 48;

    public static final String INIT_LOCK_KEY = "init:patient:profile:lock";

    public static final String SAVEORUPDATE_LOCK_KEY = "saveOrUpdate:patient:profile:lock";

//    public static final String SAVEORUPDATE_LOCK_KEY_SINGLE = "saveOrUpdate:patient:profile:lock:single";

    public static final String INIT_LOCK_KEY_BUSINESS = "init:patient:profile:lock:Business";

    public static final String TO_SAVE_OR_UPDATE_UC_PATIENT_IDS = "profile:patient:toSaveOrUpdate:ucPatientIds";

    public static final String UPDATE_BUSINESS_PATIENT_PROFILE_KEY = "patient:profile:business:lock:tableName:";


    /**
     * 生成每日订单编号的 redis key
     *
     * @param dateString
     * @return
     */
    public static String getUnReflectKey(String dateString) {
        return HEALTH_MALL_ORDER + OrderConstant.COLON + ORDER_SN + OrderConstant.COLON + dateString;
    }
}
