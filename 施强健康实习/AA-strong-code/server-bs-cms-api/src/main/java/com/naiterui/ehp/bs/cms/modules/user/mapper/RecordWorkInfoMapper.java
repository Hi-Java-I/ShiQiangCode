package com.naiterui.ehp.bs.cms.modules.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.RecordWorkInfo;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordWorkInfoVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface RecordWorkInfoMapper extends BaseMapper<RecordWorkInfo> {

    @Transactional(readOnly = true)
    List<RecordWorkInfoVO> getByUserId(@Param("userId") Long userId);

}
