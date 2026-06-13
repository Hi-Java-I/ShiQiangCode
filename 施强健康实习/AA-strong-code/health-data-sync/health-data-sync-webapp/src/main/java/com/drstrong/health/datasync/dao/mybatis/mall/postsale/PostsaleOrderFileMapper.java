package com.drstrong.health.datasync.dao.mybatis.mall.postsale;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.model.mall.postsale.PostsaleOrderFileDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface PostsaleOrderFileMapper extends BaseMapper<PostsaleOrderFileDO> {

    void batchUpdateByIds(@Param("ids") List<Long> ids);

}
