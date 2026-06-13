package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelImportEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelImportVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/20 20:13
 */
@DS(DsName.EHP)
public interface DlDoctorLabelImportMapper extends BaseMapper<DlDoctorLabelImportEntity> {

    /**
     * 导入信息插表
     * @param importList
     */
    void insertImportList(@Param("importList") List<LabelImportVO> importList);

    List<DlDoctorLabelImportEntity> getImportList(@Param("excelBatchId") String excelBatchId);
}
