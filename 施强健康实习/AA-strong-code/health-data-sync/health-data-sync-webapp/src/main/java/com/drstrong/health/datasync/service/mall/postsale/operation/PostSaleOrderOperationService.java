package com.drstrong.health.datasync.service.mall.postsale.operation;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.PostSale;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description PostSaleOrderOperationService
 * @since 2024/1/18
 */
@Slf4j
@Service
public class PostSaleOrderOperationService implements ICanalDataOperation<PostSale> {

    @Resource
    private PostSaleOrderService postSaleOrderService;

    @Override
    public String operationTableName() {
        return "e_postsale_order";
    }

    /**
     * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
     *
     * @return 表名
     */
    @Override
    public String businessUniqueType() {
        return BaseConstant.MALL_DATA_SYNC;
    }

    @Override
    public List<PostSale> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<PostSale>>() {
        });
    }

    /**
     * 数据插入/变更
     *
     * @param data 表数据
     */
    @Override
    public void doInsert(List<PostSale> data) {
        data.forEach(postSaleOrder -> postSaleOrderService.syncPostSaleOrderInfo(postSaleOrder.getId()));
    }

    /**
     * 数据变更
     *
     * @param data 表数据
     */
    @Override
    public void doUpdate(List<PostSale> data) {
        this.doInsert(data);
    }

    @Override
    public void doDelete(List<PostSale> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
