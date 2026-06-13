package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.UserReadLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2024-03-07
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface UserReadLogMapper extends BaseMapper<UserReadLogEntity> {

    /**
     * 批量插入
     *
     * @param userReadLogEntityList 入参
     * @return 总数
     * @author liuqiuyi
     * @date 2024/10/17 11:32
     */
    int batchInsert(@Param("list") List<UserReadLogEntity> userReadLogEntityList);
}
