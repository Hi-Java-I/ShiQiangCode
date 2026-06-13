package com.drstrong.health.order.utils;

import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.postsale.constants.RedisConstants;

/**
 * @ClassName: RedisKeyUtils
 * @Author:fant
 * @Description: 组织redis key 工具类
 * @Date:Create in 15:45 2020/8/4
 */
public class RedisKeyUtils {
    private RedisKeyUtils() {}

    public static final String HEALTH_MALL_ORDER = "health_mall_order";
    public static final String HEALTH_MALL_ORDER_DEPT = "mall_order_dept";
    public static final String SUBMIT = "submit";
    public static final String UPDATE = "update";
    public static final String ADD = "add";
    public static final String ORDER_SUBMIT_LOCK = HEALTH_MALL_ORDER + OrderConstant.COLON + SUBMIT;
    public static final String ORDER_UPDATE_LOCK = HEALTH_MALL_ORDER + OrderConstant.COLON + UPDATE;
    public static final String ORDER_DEPT_LOCK = HEALTH_MALL_ORDER_DEPT + OrderConstant.COLON + ADD;
    public static final String ORDER_SN = "order_sn";
    public static final Integer ORDER_SN_EXPIRE = 60 * 60 * 48;

    public static final String ORDER_SEND_ERROR = "order_send_error:";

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
