package com.drstrong.health.datasync.service.data;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.model.mall.order.dto.OrderDataCheckResultDTO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

/**
 * @author liuqiuyi
 * @date 2023/1/18 16:54
 */
@Slf4j
@Component
public class OrderDataCheckOperationHandler {
    private final Map<String, IOrderDataCheckOperation> ORDER_DATA_CHECK_OPERATE_MAP = Maps.newHashMapWithExpectedSize(8);

    @Autowired(required = false)
    List<IOrderDataCheckOperation> orderDataCheckOperationList;

    @PostConstruct
    public void postConstruct() {
        if (CollectionUtil.isEmpty(orderDataCheckOperationList)) {
            log.info("未找到任何order数据校验的处理类!!");
            return;
        }
        for (IOrderDataCheckOperation canalDataOperation : orderDataCheckOperationList) {
            Assert.notBlank(canalDataOperation.operationTableName(), () -> new BusinessException(StrFormatter.format("该类 {} 未声明要处理的table名称,请检查代码!!", canalDataOperation.getClass())));
            ORDER_DATA_CHECK_OPERATE_MAP.put(canalDataOperation.operationTableName(), canalDataOperation);
        }
    }

    /**
     * 执行数据详情校验
     *
     * @author liuqiuyi
     * @date 2022/11/16 17:06
     */
    public List<OrderDataCheckResultDTO> doCheckData(String runId, String oldTableName, Long eOrderId) {
        IOrderDataCheckOperation canalDataOperation = ORDER_DATA_CHECK_OPERATE_MAP.get(oldTableName);
        List<OrderDataCheckResultDTO> checkResultDTOList;
        try {
            checkResultDTOList = canalDataOperation.dataCheck(eOrderId);
        } catch (Exception e) {
            log.error("执行本次mallOrder数据对比任务失败,任务id是:{},对比的表名是:{},当前老的eOrderId为:{}", runId, oldTableName, eOrderId, e);
            checkResultDTOList = Lists.newArrayList(new OrderDataCheckResultDTO(oldTableName, eOrderId, e.toString()));
        }
        return checkResultDTOList;
    }

    /**
     * 执行数据总数校验
     *
     * @author liuqiuyi
     * @date 2022/11/16 17:06
     */
    public OrderDataCheckResultDTO doCheckDataTotal(String runId, String oldTableName, Long eOrderId) {
        IOrderDataCheckOperation canalDataOperation = ORDER_DATA_CHECK_OPERATE_MAP.get(oldTableName);
        OrderDataCheckResultDTO orderDataCheckResultDTO;
        try {
            orderDataCheckResultDTO = canalDataOperation.dataTotalCheck(eOrderId);
        } catch (Exception e) {
            log.error("执行本次mallOrder数据总数对比任务失败,任务id是:{},对比的表名是:{},当前老的eOrderId为:{}", runId, oldTableName, eOrderId, e);
            orderDataCheckResultDTO = new OrderDataCheckResultDTO(oldTableName, eOrderId, e.toString());
        }
        return orderDataCheckResultDTO;
    }

    /**
     * 执行数据删除
     *
     * @param deleteType 1-物理删除,0-逻辑删除
     * @author liuqiuyi
     * @date 2022/11/30 16:46
     */
    public void doDeletedData(String oldTableName, List<String> orderSnList, Integer deleteType) {
        IOrderDataCheckOperation canalDataOperation = ORDER_DATA_CHECK_OPERATE_MAP.get(oldTableName);
        try {
            canalDataOperation.deleteMoveData(orderSnList, deleteType);
        } catch (Exception e) {
            log.error("数据删除失败,执行的表名是:{},删除方式为:{},参数为:{}", oldTableName, deleteType, JSONUtil.toJsonStr(orderSnList));
        }
    }

    /**
     * 校验操作类是否存在
     *
     * @author liuqiuyi
     * @date 2022/11/16 10:16
     */
    public void checkOperationIsExist(String oldTableName) {
        if (!ORDER_DATA_CHECK_OPERATE_MAP.containsKey(oldTableName)) {
            throw new BusinessException("根据传参未找到任何处理类,不进行数据校验处理!");
        }
    }
}
