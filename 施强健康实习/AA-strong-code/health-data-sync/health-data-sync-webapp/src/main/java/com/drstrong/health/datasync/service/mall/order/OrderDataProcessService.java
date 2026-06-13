package com.drstrong.health.datasync.service.mall.order;

import java.util.List;

/**
 * @author huangpeng
 * @description OrderDataProcessService
 * @since 2024/2/4
 */

public interface OrderDataProcessService {

    void syncOrderInfoMongoDO(List<String> orderSnList);

    void syncChineseOrderItemBusinessId(String orderSn);

    void fixOrderCategoryId(Long orderItemId);
}
