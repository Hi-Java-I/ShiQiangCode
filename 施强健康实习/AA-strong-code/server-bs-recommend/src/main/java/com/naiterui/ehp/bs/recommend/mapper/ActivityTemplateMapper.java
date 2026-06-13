package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liping
 * @since 2023/4/17
 */
@Mapper
public interface ActivityTemplateMapper extends BaseMapper<ActivityTemplate> {

    List<ActivityRecordBaseInfoVO> getActivityList(@Param("key") String key);
}
