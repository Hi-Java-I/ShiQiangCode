package com.drstrong.health.datasync.dao.mybatis.mall.postsale;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderItemDO;
import com.drstrong.health.order.model.dto.SkuPrescriptionDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface PostsaleOrderItemMapper extends BaseMapper<PostsaleOrderItemDO> {

    void batchUpdateByIds(@Param("ids") List<Long> ids);

}
