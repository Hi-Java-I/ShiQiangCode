package com.naiterui.ehp.bs.cms.common.exception;

import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;

/**
 * 库存相关异常状态码
 */
public interface StockExceptionCodes extends BaseExceptionCodes {

    /**
     * 当前订单无法预分配仓库
     */
    int PRE_ASSIGN_INVENTORY_ERROR = 13080501;

    /**
     * 库存不足
     */
    int INSUFFICIENT_INVENTORY = 13080502;

    /**
     * 该订单商品无法完全分配到该药店
     */
    int ORDER_GOODS_CANT_FULLY_ASSIGNED_TO_PHARMACY = 13080503;

    /**
     * 修改库存失败
     */
    int MODIFY_STOCK_ERROR = 13080504;

    /**
     * 删除库存失败
     */
    int REMOVE_STOCK_ERROR = 13080505;
}
