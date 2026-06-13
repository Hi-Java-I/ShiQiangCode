package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorLabelDeleteDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelHistoryEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 医生标签历史表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-01-13
 */
@DS(DsName.EHP)
public interface DlDoctorLabelHistoryMapper extends BaseMapper<DlDoctorLabelHistoryEntity> {

    void batchUpdate(@Param("dto") DoctorLabelDeleteDTO dto);

    void batchDeleteByIdList(@Param("idList") List<Long> idList);

    void batchInsertList(@Param("list") List<DlDoctorLabelHistoryEntity> list);

    void batchUpdateList(@Param("list") List<DlDoctorLabelHistoryEntity> list);

    Page<LabelRecordVO> queryDoctorLabelHistoryPage(@Param("page") IPage<LabelRecordVO> page, @Param("labelId") String labelId);

    List<DlDoctorLabelHistoryEntity> selectByLabelId(@Param("labelId") String labelId);
}
