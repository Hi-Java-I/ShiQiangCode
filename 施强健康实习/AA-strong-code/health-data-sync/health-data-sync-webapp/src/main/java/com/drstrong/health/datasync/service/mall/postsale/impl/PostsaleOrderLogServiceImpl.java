package com.drstrong.health.datasync.service.mall.postsale.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.ehp.PostSaleLogMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.PostsaleOrderLogMapper;
import com.drstrong.health.datasync.model.ehp.entity.PostSaleLog;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderLogDO;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderLogService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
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
 * @description PostsaleOrderLogServiceImpl
 * @since 2024/1/18
 */
@Slf4j
@Service
@DS(DsName.MALL_POSTSALE)
public class PostsaleOrderLogServiceImpl extends ServiceImpl<PostsaleOrderLogMapper, PostsaleOrderLogDO> implements PostsaleOrderLogService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private PostsaleOrderLogService postsaleOrderLogService;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private PostSaleLogMapper postSaleLogMapper;

    @Resource
    private PostSaleOrderService postSaleOrderService;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("mall_postsale_order_log");
    }

    /**
     * 新增/变更售后日志信息
     *
     * @param postsaleOrderLogDO
     * @param postsaleSnAndTypeAndDetail
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_POSTSALE_ORDER_LOG_LOCK, name = "#postsaleSnAndTypeAndDetail", waitTime = 2, leaseTime = 3)
    public void saveOrUpdatePostsaleOrderLogInfo(PostsaleOrderLogDO postsaleOrderLogDO, String postsaleSnAndTypeAndDetail) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            PostsaleOrderLogDO logDO = getByPostsaleSnAndTypeAndDetail(postsaleOrderLogDO.getPostsaleSn(), postsaleOrderLogDO.getHandleType(), postsaleOrderLogDO.getDetail());
            if (Objects.isNull(logDO)) {
                postsaleOrderLogDO.setId(getIncrementValue());
                baseMapper.insert(postsaleOrderLogDO);
            } else {
                postsaleOrderLogDO.setId(logDO.getId());
                baseMapper.updateById(postsaleOrderLogDO);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新mall_postsale_order_log数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(postsaleOrderLogDO), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 数据同步
     *
     * @param id
     */
    @Override
    public void syncPostsaleOrderLogInfo(Long id) {
        //获取最新数据
        PostSaleLog postSaleLog = postSaleLogMapper.selectById(id);
        if (ObjectUtil.isNull(postSaleLog)) {
            log.error("保存mall_postsale_order_log数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        //售后信息
        PostsaleOrderDO postsaleOrderDO = postSaleOrderService.getByESalesId(postSaleLog.getSalesId());
        if (ObjectUtil.isNull(postsaleOrderDO)) {
            // 如果这里为null，可能是依赖的数据还没有插入导致，触发同步，然后在查询
            postSaleOrderService.syncPostSaleOrderInfo(postSaleLog.getSalesId());
            postsaleOrderDO = postSaleOrderService.getByESalesId(postSaleLog.getSalesId());
            if (ObjectUtil.isNull(postsaleOrderDO)) {
                log.error("未找到最新的售后单主表,老的salesId为:{}", postSaleLog.getSalesId());
                return;
            }
        }
        PostsaleOrderLogDO postsaleOrderLogDO = buildDataInfo(postsaleOrderDO, postSaleLog);
        String key = postsaleOrderLogDO.getPostsaleSn() + StrUtil.COLON + postsaleOrderLogDO.getHandleType() + StrUtil.COLON + postsaleOrderLogDO.getDetail();
        postsaleOrderLogService.saveOrUpdatePostsaleOrderLogInfo(postsaleOrderLogDO, key);
    }

    /**
     * 构建数据
     *
     * @param postsaleOrderDO
     * @param postSaleLog
     * @return
     */
    public PostsaleOrderLogDO buildDataInfo(PostsaleOrderDO postsaleOrderDO, PostSaleLog postSaleLog) {
        PostsaleOrderLogDO postsaleOrderLogDO = new PostsaleOrderLogDO();
        postsaleOrderLogDO.setPostsaleId(postsaleOrderDO.getId());
        postsaleOrderLogDO.setPostsaleSn(postsaleOrderDO.getPostsaleSn());
        postsaleOrderLogDO.setDetail(postSaleLog.getContent());
        Pair<Integer, String> pair = getHandleType(postSaleLog.getBeforeOrderStatus());
        postsaleOrderLogDO.setHandleType(pair.getLeft());
        postsaleOrderLogDO.setHandleContent(pair.getRight());
        postsaleOrderLogDO.setAfterPostsaleStatus(postSaleLog.getAfterOrderStatus());
        postsaleOrderLogDO.setBeforePostsaleStatus(getBeforePostsaleStatus(postsaleOrderLogDO.getHandleType(), postsaleOrderLogDO.getAfterPostsaleStatus()));
        postsaleOrderLogDO.setCreatedAt(DateUtils.dateToLocalDateTime(postSaleLog.getCreatedAt()));
        postsaleOrderLogDO.setCreatedBy(postsaleOrderDO.getCreatedBy());
        postsaleOrderLogDO.setChangedAt(DateUtils.dateToLocalDateTime(postSaleLog.getChangedAt()));
        postsaleOrderLogDO.setChangedBy(postsaleOrderDO.getChangedBy());
        postsaleOrderLogDO.setVersion(postSaleLog.getVersion());
        return postsaleOrderLogDO;
    }

    private Integer getBeforePostsaleStatus(Integer handleType, Integer afterPostsaleStatus) {
        if (handleType == 1) {
            return -1;
        } else if (handleType == 2 && afterPostsaleStatus == 2) {
            //确认收货 --已结束
            return 4;
        } else if (handleType == 2 && afterPostsaleStatus == 0) {
            //确认收货 --已收货待退款
            return 0;
        } else if (handleType == 5 && afterPostsaleStatus == 4) {
            //确认退款 -- 待收货已退款
            return 4;
        } else if (handleType == 5 && afterPostsaleStatus == 2) {
            //确认退款 -- 已结束
            return 1;
        } else if (handleType == 3 || handleType == 7) {
            //修改金额/退款失败
            return afterPostsaleStatus;
        } else if (handleType == 9) {
            //取消订单
            return 0;
        }
        return -1;
    }

    private Pair<Integer, String> getHandleType(String beforeOrderStatus) {
        if (beforeOrderStatus.equals("发起售后")) {
            return Pair.of(1, "发起售后单");
        } else if (beforeOrderStatus.equals("确认收货")) {
            return Pair.of(2, "确认收货");
        } else if (beforeOrderStatus.equals("修改金额")) {
            return Pair.of(3, "修改金额");
        } else if (beforeOrderStatus.equals("确认退款")) {
            return Pair.of(5, "确认退款");
        } else if (beforeOrderStatus.equals("仓库同步库存")) {
            return Pair.of(2, "确认收货");
        } else if (beforeOrderStatus.equals("退款失败")) {
            return Pair.of(7, "退款失败");
        } else if (beforeOrderStatus.equals("取消订单")) {
            return Pair.of(9, "整单取消——发起售后单");
        }
        return Pair.of(0, "UNKNOWN");
    }

    public PostsaleOrderLogDO getByPostsaleSnAndTypeAndDetail(String postsaleSn, Integer handleType, String detail) {
        LambdaQueryWrapper<PostsaleOrderLogDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderLogDO>()
                .eq(PostsaleOrderLogDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PostsaleOrderLogDO::getHandleType, handleType)
                .eq(PostsaleOrderLogDO::getPostsaleSn, postsaleSn)
                .eq(PostsaleOrderLogDO::getDetail, detail);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateBatchByPostsaleId(List<Long> postsaleOrderIds) {
        LambdaQueryWrapper<PostsaleOrderLogDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderLogDO>()
                .eq(PostsaleOrderLogDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderLogDO::getPostsaleId, postsaleOrderIds);
        List<PostsaleOrderLogDO> postsaleOrderLogDOList = baseMapper.selectList(queryWrapper);
        for (PostsaleOrderLogDO postsaleOrderLogDO : postsaleOrderLogDOList) {
            postsaleOrderLogDO.setDelFlag(DelFlagEnum.IS_DELETED.getCode());
        }
        updateBatchById(postsaleOrderLogDOList);
    }

}
