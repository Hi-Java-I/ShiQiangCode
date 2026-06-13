package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;
import com.naiterui.ehp.bp.domain.activity.ActivityDisease;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author huangpeng
 * @description ActivityDiseaseMapper
 * @since 2024/8/7
 */
@Mapper
public interface ActivityDiseaseMapper extends BaseMapper<ActivityDisease> {

    IPage<ActivityDiseaseVO> getActivityDiseasePage(Page<Long> pageParam, @Param("patientUcId") Long patientUcId);
}
