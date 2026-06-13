package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrTeamMember;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
@DS(DsName.EHP)
public interface DrTeamMemberMapper extends BaseMapper<DrTeamMember> {


}
