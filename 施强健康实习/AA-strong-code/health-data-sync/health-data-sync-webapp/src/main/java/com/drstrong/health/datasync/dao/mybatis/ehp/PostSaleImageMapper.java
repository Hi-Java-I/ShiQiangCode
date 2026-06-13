package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.PostSaleImage;

/**
 * @author huangpeng
 * @description PostSaleImageMapper
 * @since 2024/1/18
 */
@DS(DsName.EHP)
public interface PostSaleImageMapper extends BaseMapper<PostSaleImage> {
}
