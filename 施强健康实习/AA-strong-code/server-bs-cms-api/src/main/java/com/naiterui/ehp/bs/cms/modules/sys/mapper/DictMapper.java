package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dict;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import org.springframework.transaction.annotation.Transactional;

/**
 * 数据字典
 */
public interface DictMapper extends BaseMapper<Dict> {
    @Transactional(readOnly = true)
    List<DictVO> getByType(@Param("type") String type);

}
