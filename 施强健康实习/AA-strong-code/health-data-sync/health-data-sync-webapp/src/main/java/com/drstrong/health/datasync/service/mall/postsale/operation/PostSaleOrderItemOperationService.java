package com.drstrong.health.datasync.service.mall.postsale.operation;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.PostSaleItem;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderItemService;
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
public class PostSaleOrderItemOperationService implements ICanalDataOperation<PostSaleItem> {

    @Resource
    private PostsaleOrderItemService postsaleOrderItemService;

    @Override
    public String operationTableName() {
        return "e_postsale_order_item";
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
    public List<PostSaleItem> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<PostSaleItem>>() {
        });
    }

    /**
     * 数据插入/变更
     *
     * @param data 表数据
     */
    @Override
    public void doInsert(List<PostSaleItem> data) {
        data.forEach(postsaleOrderItem -> postsaleOrderItemService.syncPostsaleOrderItemInfo(postsaleOrderItem.getId()));
    }

    /**
     * 数据变更
     *
     * @param data 表数据
     */
    @Override
    public void doUpdate(List<PostSaleItem> data) {
        this.doInsert(data);
    }

    @Override
    public void doDelete(List<PostSaleItem> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
