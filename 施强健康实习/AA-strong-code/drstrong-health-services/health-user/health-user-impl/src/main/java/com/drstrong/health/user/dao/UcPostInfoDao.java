package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.entity.UcPostInfoEntity;
import org.apache.ibatis.annotations.Mapper;


/**
 * 岗位 mapper
 * @author gujiadi@cnstrong.cn
 * @since 2021/11/1
 */
@Mapper
public interface UcPostInfoDao extends BaseMapper<UcPostInfoEntity> {
    /**
     * 查询岗位信息
     */
    IPage<UcPostInfoEntity> getPostList(Page<UcPostInfoEntity> page);
}
