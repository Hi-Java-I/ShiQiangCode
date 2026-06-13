package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.mall.entity.PostSale;
import com.naiterui.ehp.bs.cms.modules.mall.entity.PostSaleRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

@DS(DsName.EHP)
public interface PostsaleRecordMapper extends BaseMapper<PostSaleRecord> {

    List<PostSaleRecord> findByPostsaleIdListAndTypes(@Param("postsaleIdList") Collection<Long> postsaleIdList, @Param("typesList") Collection<Integer> typesList);

}
