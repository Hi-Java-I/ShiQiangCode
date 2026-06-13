package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.medicine.ChineseMedicine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liping
 * @since 2022/4/22
 */
@Mapper
public interface ChineseMedicineMapper extends BaseMapper<ChineseMedicine> {

    List<ChineseMedicine> getMedicineCodeByIds(@Param("ids") List<Long> ids);

}
