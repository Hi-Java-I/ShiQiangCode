package com.drstrong.health.datasync.service.mall.postsale.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.datasync.dao.mybatis.mall.postsale.*;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderDO;
import com.drstrong.health.datasync.service.mall.postsale.*;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description PostsaleDataProcessServiceImpl
 * @since 2024/1/19
 */
@Slf4j
@Service
public class PostsaleDataProcessServiceImpl implements PostsaleDataProcessService {

    @Autowired
    private PostsaleOrderMapper postsaleOrderMapper;

    @Autowired
    private PostsaleOrderItemMapper postsaleOrderItemMapper;

    @Autowired
    private PostsaleOrderRecordMapper postsaleOrderRecordMapper;

    @Autowired
    private PostsaleOrderFileMapper postsaleOrderFileMapper;

    @Autowired
    private PostsaleOrderLogMapper postsaleOrderLogMapper;

    @Autowired
    private PostSaleOrderService postSaleOrderService;

    @Autowired
    private PostsaleOrderFileService postsaleOrderFileService;

    @Autowired
    private PostsaleOrderItemService postsaleOrderItemService;

    @Autowired
    private PostsaleOrderLogService postsaleOrderLogService;

    @Autowired
    private PostsaleOrderRecordService postsaleOrderRecordService;

    /**
     * 售后模块数据回滚(逻辑删除)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void postSaleDataRollback() {
        log.info("售后模块数据回滚开始;");
        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            LambdaQueryWrapper<PostsaleOrderDO> queryWrapper = new LambdaQueryWrapper<PostsaleOrderDO>()
                    .eq(PostsaleOrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .eq(PostsaleOrderDO::getESalesId, 0)
                    .last("limit 500");
            List<PostsaleOrderDO> postsaleOrderDOS = postsaleOrderMapper.selectList(queryWrapper);
            if (CollectionUtil.isEmpty(postsaleOrderDOS)) {
                log.info("售后模块待回滚的数据为空;");
                return;
            }
            List<Long> postsaleOrderIds = postsaleOrderDOS.stream().map(PostsaleOrderDO::getId).collect(Collectors.toList());
            log.info("售后模块待回滚售后记录ID列表,postsaleOrderIds:{}", JSONObject.toJSONString(postsaleOrderIds));
            //售后记录逻辑删除
            postSaleOrderService.updateBatchByPostsaleId(postsaleOrderIds);
            //售后明细逻辑删除
            postsaleOrderItemService.updateBatchByPostsaleId(postsaleOrderIds);
            //售后原因逻辑删除
            postsaleOrderRecordService.updateBatchByPostsaleId(postsaleOrderIds);
            //售后文件逻辑删除
            postsaleOrderFileService.updateBatchByPostsaleId(postsaleOrderIds);
            //售后日志逻辑删除
            postsaleOrderLogService.updateBatchByPostsaleId(postsaleOrderIds);
        }
        log.info("售后模块数据回滚结束;");
    }

    /**
     * 同步表售后编号记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncPostSaleSn() {
        return;
        /*for (int i = 0; i < Integer.MAX_VALUE; i++) {
            //售后明细记录同步售后编号
            LambdaQueryWrapper<PostsaleOrderItemDO> postsaleOrderItemDOlambdaQueryWrapper = new LambdaQueryWrapper<PostsaleOrderItemDO>()
                    .eq(PostsaleOrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .eq(PostsaleOrderItemDO::getPostsaleSn, "")
                    .last("limit 1000");
            List<PostsaleOrderItemDO> postsaleOrderItemDOList = postsaleOrderItemMapper.selectList(postsaleOrderItemDOlambdaQueryWrapper);
            if (CollectionUtil.isNotEmpty(postsaleOrderItemDOList)) {
                postsaleOrderItemMapper.batchUpdateByIds(postsaleOrderItemDOList.stream().map(PostsaleOrderItemDO::getId).collect(Collectors.toList()));
            }

            //售后原因记录同步售后编号
            LambdaQueryWrapper<PostsaleOrderRecordDO> postsaleOrderRecordDOlambdaQueryWrapper = new LambdaQueryWrapper<PostsaleOrderRecordDO>()
                    .eq(PostsaleOrderRecordDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .eq(PostsaleOrderRecordDO::getPostsaleSn, "")
                    .last("limit 1000");
            List<PostsaleOrderRecordDO> postsaleOrderRecordDOList = postsaleOrderRecordMapper.selectList(postsaleOrderRecordDOlambdaQueryWrapper);
            if (CollectionUtil.isNotEmpty(postsaleOrderRecordDOList)) {
                postsaleOrderRecordMapper.batchUpdateByIds(postsaleOrderRecordDOList.stream().map(PostsaleOrderRecordDO::getId).collect(Collectors.toList()));
            }

            //售后文件记录同步售后编号
            LambdaQueryWrapper<PostsaleOrderFileDO> postsaleOrderFileDOlambdaQueryWrapper = new LambdaQueryWrapper<PostsaleOrderFileDO>()
                    .eq(PostsaleOrderFileDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .eq(PostsaleOrderFileDO::getPostsaleSn, "")
                    .last("limit 1000");
            List<PostsaleOrderFileDO> postsaleOrderFileDOList = postsaleOrderFileMapper.selectList(postsaleOrderFileDOlambdaQueryWrapper);
            if (CollectionUtil.isNotEmpty(postsaleOrderFileDOList)) {
                postsaleOrderFileMapper.batchUpdateByIds(postsaleOrderFileDOList.stream().map(PostsaleOrderFileDO::getId).collect(Collectors.toList()));
            }
            //售后日志记录同步售后编号
            LambdaQueryWrapper<PostsaleOrderLogDO> postsaleOrderLogDOlambdaQueryWrapper = new LambdaQueryWrapper<PostsaleOrderLogDO>()
                    .eq(PostsaleOrderLogDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .eq(PostsaleOrderLogDO::getPostsaleSn, "")
                    .last("limit 1000");
            List<PostsaleOrderLogDO> postsaleOrderLogDOList = postsaleOrderLogMapper.selectList(postsaleOrderLogDOlambdaQueryWrapper);
            if (CollectionUtil.isNotEmpty(postsaleOrderLogDOList)) {
                postsaleOrderLogMapper.batchUpdateByIds(postsaleOrderLogDOList.stream().map(PostsaleOrderLogDO::getId).collect(Collectors.toList()));
            }
        }*/
    }

}
