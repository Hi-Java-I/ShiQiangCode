package com.drstrong.health.order.facade;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.model.vo.MyOrderVO;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/9 19:45
 */
public interface ICombineOrderFacade {
    List<MyOrderVO> getSubOrderPage(OrderQuery orderQuery, Page<?> page);
}
