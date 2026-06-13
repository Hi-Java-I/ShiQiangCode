package com.drstrong.health.datasync.service.mall.postsale.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.ehp.OrderMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.PostSaleRecordMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.PostsaleOrderRecordMapper;
import com.drstrong.health.datasync.model.ehp.entity.Order;
import com.drstrong.health.datasync.model.ehp.entity.PostSaleRecord;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderRecordDO;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderRecordService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description PostsaleOrderRecordServiceImpl
 * @since 2024/1/18
 */
@Slf4j
@Service
@DS(DsName.MALL_POSTSALE)
public class PostsaleOrderRecordServiceImpl extends ServiceImpl<PostsaleOrderRecordMapper, PostsaleOrderRecordDO> implements PostsaleOrderRecordService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private PostsaleOrderRecordService postsaleOrderRecordService;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private PostSaleRecordMapper postSaleRecordMapper;

    @Resource
    private PostSaleOrderService postSaleOrderService;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    private OrderMapper orderMapper;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("mall_postsale_order_record");
    }

    /**
     * 新增/修改售后备注
     * postsaleSn + recordType 确定记录唯一性
     *
     * @param postsaleOrderRecord
     * @param postsaleSn
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_POSTSALE_ORDER_RECORD_LOCK, name = "#postsaleSn", waitTime = 2, leaseTime = 3)
    public void saveOrUpdatePostsaleOrderRecordInfo(PostsaleOrderRecordDO postsaleOrderRecord, String postsaleSn) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            PostsaleOrderRecordDO orderRecord = getByPostsaleSnAndRecordType(postsaleSn, postsaleOrderRecord.getRecordType());
            if (Objects.isNull(orderRecord)) {
                postsaleOrderRecord.setId(getIncrementValue());
                baseMapper.insert(postsaleOrderRecord);
            } else {
                postsaleOrderRecord.setId(orderRecord.getId());
                baseMapper.updateById(postsaleOrderRecord);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新e_postsale_order_record数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(postsaleOrderRecord), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 上层代码中已经加锁并启动了事务,这里就不重新加锁了
     *
     * @author liuqiuyi
     * @date 2024/3/24 14:19
     */
    @Override
    public void noLockSaveOrUpdatePostsaleOrderRecordInfo(PostsaleOrderRecordDO postsaleOrderRecord, String postsaleSn) {
        PostsaleOrderRecordDO orderRecord = getByPostsaleSnAndRecordType(postsaleSn, postsaleOrderRecord.getRecordType());
        if (Objects.isNull(orderRecord)) {
            postsaleOrderRecord.setId(getIncrementValue());
            baseMapper.insert(postsaleOrderRecord);
        } else {
            postsaleOrderRecord.setId(orderRecord.getId());
            baseMapper.updateById(postsaleOrderRecord);
        }
    }

    /**
     * 数据同步
     */
    @Override
    public void syncPostsaleOrderRecordInfo(Long id) {
        //获取最新数据
        PostSaleRecord postSaleRecord = postSaleRecordMapper.selectById(id);
        if (ObjectUtil.isNull(postSaleRecord)) {
            log.error("保存e_postsale_order_record数据失败,老数据库中未查到相关信息,PostSaleId为:{}", id);
            return;
        }
        if (postSaleRecord.getRecordType() == 1) {
            log.info("售后发起售后原因已同步,id:{}", id);
            return;
        }
        //售后信息
        Long postsaleId = postSaleRecord.getPostsaleId();
        PostsaleOrderDO postsaleOrderDO = null;
        if (postsaleId != 0L) {
            postsaleOrderDO = postSaleOrderService.getByESalesId(postsaleId);
            if (Objects.isNull(postsaleOrderDO)) {
                // 如果这里为null，可能是依赖的数据还没有插入导致，触发同步，然后在查询
                postSaleOrderService.syncPostSaleOrderInfo(postsaleId);
                postsaleOrderDO = postSaleOrderService.getByESalesId(postsaleId);
            }
        } else {
            Long orderId = postSaleRecord.getOrderId();
            Order order = orderMapper.selectById(orderId);
            if (Objects.nonNull(order)) {
                List<PostsaleOrderDO> postsaleOrderDOList = postSaleOrderService.getByOrderSn(order.getOrderSn());
                if (CollectionUtil.isNotEmpty(postsaleOrderDOList)) {
                    postsaleOrderDO = postsaleOrderDOList.iterator().next();
                }
            }
        }
        if (ObjectUtil.isNull(postsaleOrderDO)) {
            log.error("根据老的售后id未查询到最新的售后信息,PostSaleId为:{}", postSaleRecord.getPostsaleId());
            return;
        }
        //售后信息
        PostsaleOrderRecordDO postsaleOrderRecordDO = buildDataInfo(postSaleRecord, postsaleOrderDO);
        postsaleOrderRecordService.saveOrUpdatePostsaleOrderRecordInfo(postsaleOrderRecordDO, postsaleOrderRecordDO.getPostsaleSn());
    }

    /**
     * 构建数据
     *
     * @param postSaleRecord
     * @return
     */
    public PostsaleOrderRecordDO buildDataInfo(PostSaleRecord postSaleRecord, PostsaleOrderDO postsaleOrderDO) {
        PostsaleOrderRecordDO postsaleOrderRecordDO = new PostsaleOrderRecordDO();
        postsaleOrderRecordDO.setRecordType(postSaleRecord.getRecordType());
        postsaleOrderRecordDO.setRemark(postSaleRecord.getSalesReason());
        postsaleOrderRecordDO.setPostsaleId(postsaleOrderDO.getId());
        postsaleOrderRecordDO.setPostsaleSn(postsaleOrderDO.getPostsaleSn());
        postsaleOrderRecordDO.setPostsaleReasonId(postSaleRecord.getSalesSelection().longValue());
        postsaleOrderRecordDO.setCreatedAt(DateUtils.dateToLocalDateTime(postSaleRecord.getCreatedAt()));
        postsaleOrderRecordDO.setCreatedBy(postsaleOrderDO.getCreatedBy());
        postsaleOrderRecordDO.setChangedAt(DateUtils.dateToLocalDateTime(postSaleRecord.getChangedAt()));
        postsaleOrderRecordDO.setChangedBy(postsaleOrderDO.getChangedBy());
        postsaleOrderRecordDO.setDelFlag(postSaleRecord.getDelFlag());
        return postsaleOrderRecordDO;
    }

    /**
     * 根据售后编号查询
     *
     * @param postsaleSn
     * @return
     */
    public PostsaleOrderRecordDO getByPostsaleSnAndRecordType(String postsaleSn, Integer recordType) {
        LambdaQueryWrapper<PostsaleOrderRecordDO> lambdaQueryWrapper = new LambdaQueryWrapper<PostsaleOrderRecordDO>()
                .eq(PostsaleOrderRecordDO::getPostsaleSn, postsaleSn)
                .eq(PostsaleOrderRecordDO::getRecordType, recordType);
        return baseMapper.selectOne(lambdaQueryWrapper);
    }

    @Override
    public void updateBatchByPostsaleId(List<Long> postsaleOrderIds) {
        LambdaQueryWrapper<PostsaleOrderRecordDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderRecordDO>()
                .eq(PostsaleOrderRecordDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderRecordDO::getPostsaleId, postsaleOrderIds);
        List<PostsaleOrderRecordDO> postsaleOrderRecordDOList = baseMapper.selectList(queryWrapper);
        for (PostsaleOrderRecordDO postsaleOrderRecordDO : postsaleOrderRecordDOList) {
            postsaleOrderRecordDO.setDelFlag(DelFlagEnum.IS_DELETED.getCode());
        }
        updateBatchById(postsaleOrderRecordDOList);
    }

}
