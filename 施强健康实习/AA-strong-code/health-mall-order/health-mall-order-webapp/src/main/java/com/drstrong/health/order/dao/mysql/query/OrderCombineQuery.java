package com.drstrong.health.order.dao.mysql.query;

import com.drstrong.health.order.model.entity.OrderCombineDO;
import lombok.Data;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/6 20:25
 */
@Data
public class OrderCombineQuery extends OrderCombineDO {
    private static final long serialVersionUID = -2325068242524766801L;
    /**
     * 创建(提交)时间
     */
    private Date createdBeginAt;

    private Date createdEndAt;

    /**
     * 修改时间
     */
    private Date changedBeginAt;

    private Date changedEndAt;

}
