package com.drstrong.health.order.dao.mysql.query;

import com.drstrong.health.order.model.entity.OrderDO;
import lombok.Data;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/9 17:31
 */
@Data
public class OrderQuery extends OrderDO {
    private static final long serialVersionUID = 5629153466550767498L;

    private List<Integer> orderTypeList;
}
