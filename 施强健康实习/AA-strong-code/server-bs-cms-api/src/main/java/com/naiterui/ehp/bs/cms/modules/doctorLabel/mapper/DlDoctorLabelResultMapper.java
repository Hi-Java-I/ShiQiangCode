package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorLabelDeleteDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.QueryDoctorLabelPageRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.DoctorInfoVO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 医生-标签表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-01-13
 */
@DS(DsName.EHP)
public interface DlDoctorLabelResultMapper extends BaseMapper<DlDoctorLabelResultEntity> {

    List<DlDoctorLabelResultEntity> selectDoctorLabelList(@Param("labelDate") Date labelDate);

    List<DlDoctorLabelResultEntity> selectByLabelId(@Param("labelId") String labelId);

    Integer selectDoctorLabelCount(@Param("labelId") String labelId, @Param("doctorId") Long doctorId);

    Page<DoctorInfoVO> queryDoctorLabelPage(@Param("page") IPage<DoctorInfoVO> page, @Param("request") QueryDoctorLabelPageRequest request);

    void batchDelete(@Param("dto") DoctorLabelDeleteDTO dto);

    void deleteBy(@Param("labelId") String labelId);

    void batchDeleteByIdList(@Param("idList") List<Long> idList);

    void batchInsertList(@Param("list") List<DlDoctorLabelResultEntity> list);

    void batchUpdateList(@Param("list") List<DlDoctorLabelResultEntity> list);

    List<Long> getByLabelId(@Param("labels") List<String> labels , @Param("size")Integer size);

    Integer getCountByLabelType(@Param("labelType") Integer labelType);

    Integer getCountByLabelId(@Param("labelId") String labelId);

    List<Long> getUcDoctorIdsByLabelId(@Param("labels") List<String> labels);
}
