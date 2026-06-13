package com.drstrong.health.datasync.service.data;

import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckResultDTO;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/1/18 16:39
 */
public interface IOrderDataCheckOperation {
    /**
     * 要关注的表名,这里指要接收哪张表的 binlog
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    String operationTableName();

    /**
     * 数据总条数校验
     *
     * @param eOrderId 老的订单 id
     * @return 校验结果
     * @author liuqiuyi
     * @date 2022/11/17 10:04
     */
    OrderDataCheckResultDTO dataTotalCheck(Long eOrderId);

    /**
     * 部分数据检查,默认为 前 15 天数据
     *
     * @param eOrderId 老的订单 id
     * @return 校验结果
     * @author liuqiuyi
     * @date 2022/11/15 13:58
     */
    List<OrderDataCheckResultDTO> dataCheck(Long eOrderId);

    /**
     * 逻辑/物理 删除迁移过来的数据,用于异常情况下删除数据
     *
     * @param orderSnList 订单编码
     * @param deleteType  1-物理删除,0-逻辑删除
     * @author liuqiuyi
     * @date 2022/11/30 15:31
     */
    void deleteMoveData(List<String> orderSnList, Integer deleteType);
}
