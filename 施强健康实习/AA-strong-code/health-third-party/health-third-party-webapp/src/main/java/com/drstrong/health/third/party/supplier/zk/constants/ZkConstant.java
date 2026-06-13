package com.drstrong.health.third.party.supplier.zk.constants;

import lombok.Data;

/**
 * @author liuqiuyi
 * @date 2023/7/12 17:42
 */
@Data
public class ZkConstant {
    /**
     * 8：振康药品库存查询
     */
    public static final int ZK_INVENTORY_QUERY = 8;

    /**
     * 9：振康商品信息查询
     */
    public static final int ZK_GOODS_QUERY = 9;

    /**
     * 10：振康商品图片查询
     */
    public static final int ZK_GOODS_PIC_QUERY = 10;

    /**
     * 11：振康商品同步
     */
    public static final int ZK_GOODS_SYNC = 11;

    /**
     * 12：订单推送
     */
    public static final int ZK_SEND_ORDER = 12;

    /**
     * 13：订单同步
     */
    public static final int ZK_SYNC_ORDER = 13;

    /**
     * 14：订单取消
     */
    public static final int ZK_CANCEL_ORDER = 14;
}
