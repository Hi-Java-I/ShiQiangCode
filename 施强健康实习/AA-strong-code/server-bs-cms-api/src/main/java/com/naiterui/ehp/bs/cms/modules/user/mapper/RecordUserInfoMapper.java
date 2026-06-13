package com.naiterui.ehp.bs.cms.modules.user.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.RecordUserInfo;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordUserInfoVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface RecordUserInfoMapper extends BaseMapper<RecordUserInfo> {

    @Transactional(readOnly = true)
    RecordUserInfoVO getByUserId(@Param("userId") Long userId, @Param("userType") Integer userType);
}
