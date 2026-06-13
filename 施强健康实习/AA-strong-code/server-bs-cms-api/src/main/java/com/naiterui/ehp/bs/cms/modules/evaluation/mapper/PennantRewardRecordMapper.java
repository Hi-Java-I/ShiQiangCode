package com.naiterui.ehp.bs.cms.modules.evaluation.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.evaluation.remote.domain.dto.PennantRewardRecordSearchDTO;
import com.drstrong.health.evaluation.remote.domain.vo.PennantRewardRecordListVO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.evaluation.entity.PennantRewardRecord;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 赠送锦旗记录表 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2022-08-08
 */
@Repository
@DS(DsName.EHP)
public interface PennantRewardRecordMapper extends BaseMapper<PennantRewardRecord> {

    @Transactional(readOnly = true)
    List<PennantRewardRecordListVO> listPennantRewardRecordWithoutPage(@Param("queryDTO") PennantRewardRecordSearchDTO queryDTO);
}
