package com.drstrong.health.third.party.supplier.yt.constants;

import lombok.Data;

/**
 * @author liuqiuyi
 * @date 2023/7/12 17:42
 */
@Data
public class YtConstant {
    /**
     * 12：英特获取token
     */
    public static final int YT_GET_TOKEN = 12;

    /**
     * 13：英特药品库存价格查询
     */
    public static final int YT_INVENTORY_QUERY = 13;

    /**
     * 14：英特订单推送
     */
    public static final int YT_SEND_ORDER= 14;

    /**
     * 15：英特订单同步
     */
    public static final int YT_SYNC_ORDER= 15;
}
