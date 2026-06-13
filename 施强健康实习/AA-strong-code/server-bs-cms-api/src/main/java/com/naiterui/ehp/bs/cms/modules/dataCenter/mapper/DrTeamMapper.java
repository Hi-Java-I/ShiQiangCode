package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;



import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
@DS(DsName.EHP)
public interface DrTeamMapper  extends BaseMapper<DrTeam> {




}
