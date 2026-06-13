package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.SpecialDataConfiguration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/9/2
 */
@Mapper
public interface SpecialDataConfigurationMapper extends BaseMapper<SpecialDataConfiguration> {

    List<String> getBusinessByScene(@Param("businessScene") String businessScene);
}
