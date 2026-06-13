package com.drstrong.health.datasync.service.mall.postsale.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.ehp.PostSaleImageMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.PostsaleOrderFileMapper;
import com.drstrong.health.datasync.model.ehp.entity.PostSaleImage;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderFileDO;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.postsale.PostSaleOrderService;
import com.drstrong.health.datasync.service.mall.postsale.PostsaleOrderFileService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description PostsaleOrderFileServiceImpl
 * @since 2024/1/18
 */
@Slf4j
@Service
@DS(DsName.MALL_POSTSALE)
public class PostsaleOrderFileServiceImpl extends ServiceImpl<PostsaleOrderFileMapper, PostsaleOrderFileDO> implements PostsaleOrderFileService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private PostsaleOrderFileService postsaleOrderFileService;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private PostSaleImageMapper postSaleImageMapper;

    @Resource
    private PostSaleOrderService postSaleOrderService;

    @Value("${b2c.old.file.path.prefix:https://filetest.drstrong.cn/postsale}")
    private String oldFilePathPrefix;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("mall_postsale_order_file");
    }

    /**
     * 新增/修改售后单文件
     *
     * @param postsaleOrderFileDO
     * @param postsaleSnAndUrl
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_POSTSALE_ORDER_FILE_LOCK, name = "#postsaleSnAndUrl", waitTime = 2, leaseTime = 3)
    public void saveOrUpdatePostSaleOrderFile(PostsaleOrderFileDO postsaleOrderFileDO, String postsaleSnAndUrl) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            PostsaleOrderFileDO fileDO = getByPostsaleSnAndUrl(postsaleOrderFileDO.getPostsaleSn(), postsaleOrderFileDO.getUrl());
            if (Objects.isNull(fileDO)) {
                postsaleOrderFileDO.setId(getIncrementValue());
                baseMapper.insert(postsaleOrderFileDO);
            } else {
                postsaleOrderFileDO.setId(fileDO.getId());
                baseMapper.updateById(postsaleOrderFileDO);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新mall_postsale_order_file数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(postsaleOrderFileDO), e);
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
    public void syncPostSaleOrderFileInfo(Long id) {
        //获取最新数据
        PostSaleImage postSaleImage = postSaleImageMapper.selectById(id);
        if (ObjectUtil.isNull(postSaleImage)) {
            log.error("保存mall_postsale_order_file数据失败,老数据库中未查到相关信息,id:{}", id);
            return;
        }
        PostsaleOrderDO postsaleOrderDO = postSaleOrderService.getByESalesId(postSaleImage.getPostsaleId());
        if (Objects.isNull(postsaleOrderDO)) {
            // 如果这里为null，可能是依赖的数据还没有插入导致，触发同步，然后在查询
            postSaleOrderService.syncPostSaleOrderInfo(postSaleImage.getPostsaleId());
            postsaleOrderDO = postSaleOrderService.getByESalesId(postSaleImage.getPostsaleId());
            if (ObjectUtil.isNull(postsaleOrderDO)) {
                log.error("未找到最新的售后单主表,老的salesId为:{}", postSaleImage.getPostsaleId());
                return;
            }
        }
        PostsaleOrderFileDO postsaleOrderFileDO = buildDataInfo(postsaleOrderDO, postSaleImage);
        postsaleOrderFileService.saveOrUpdatePostSaleOrderFile(postsaleOrderFileDO, postsaleOrderFileDO.getPostsaleSn() + StrUtil.COLON + postsaleOrderFileDO.getUrl());
    }

    /**
     * 构建数据
     *
     * @param postSaleImage
     * @return
     */
    public PostsaleOrderFileDO buildDataInfo(PostsaleOrderDO postsaleOrderDO, PostSaleImage postSaleImage) {
        PostsaleOrderFileDO postsaleOrderFileDO = new PostsaleOrderFileDO();
        postsaleOrderFileDO.setPostsaleId(postsaleOrderDO.getId());
        postsaleOrderFileDO.setPostsaleSn(postsaleOrderDO.getPostsaleSn());
        postsaleOrderFileDO.setType(0);
        postsaleOrderFileDO.setSort(postSaleImage.getImgNum());
        postsaleOrderFileDO.setUrl(getFileUlr(postSaleImage.getPath()));
        postsaleOrderFileDO.setCreatedAt(DateUtils.dateToLocalDateTime(postSaleImage.getCreatedAt()));
        postsaleOrderFileDO.setCreatedBy(postsaleOrderDO.getCreatedBy());
        postsaleOrderFileDO.setChangedAt(DateUtils.dateToLocalDateTime(postSaleImage.getChangedAt()));
        postsaleOrderFileDO.setChangedBy(postsaleOrderDO.getChangedBy());
        postsaleOrderFileDO.setVersion(postSaleImage.getVersion());
        return postsaleOrderFileDO;
    }

    public String getFileUlr(String path) {
        return oldFilePathPrefix + path;
    }

    public PostsaleOrderFileDO getByPostsaleSnAndUrl(String postsaleSn, String url) {
        LambdaQueryWrapper<PostsaleOrderFileDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderFileDO>()
                .eq(PostsaleOrderFileDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(PostsaleOrderFileDO::getPostsaleSn, postsaleSn)
                .eq(PostsaleOrderFileDO::getUrl, url);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateBatchByPostsaleId(List<Long> postsaleOrderIds) {
        LambdaQueryWrapper<PostsaleOrderFileDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderFileDO>()
                .eq(PostsaleOrderFileDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(PostsaleOrderFileDO::getPostsaleId, postsaleOrderIds);
        List<PostsaleOrderFileDO> postsaleOrderFileDOList = baseMapper.selectList(queryWrapper);
        for (PostsaleOrderFileDO postsaleOrderFileDO : postsaleOrderFileDOList) {
            postsaleOrderFileDO.setDelFlag(DelFlagEnum.IS_DELETED.getCode());
        }
        updateBatchById(postsaleOrderFileDOList);
    }
}
