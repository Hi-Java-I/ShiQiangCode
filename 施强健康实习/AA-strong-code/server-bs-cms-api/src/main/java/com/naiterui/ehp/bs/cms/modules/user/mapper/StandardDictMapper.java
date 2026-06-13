package com.naiterui.ehp.bs.cms.modules.user.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.StandardDict;
import com.naiterui.ehp.bs.cms.modules.user.vo.StandardDictVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface StandardDictMapper extends BaseMapper<StandardDict> {

    @Transactional(readOnly = true)
    List<StandardDictVO> getAll();

    String getNameByCode(@Param("nationCode") String nationCode);
}
