package com.naiterui.ehp.bs.cms.modules.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.RecordWorkContract;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordWorkContractVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface RecordWorkContractMapper extends BaseMapper<RecordWorkContract> {

    @Transactional(readOnly = true)
    List<RecordWorkContractVO> getByUserId(@Param("userId") Long userId);

}
