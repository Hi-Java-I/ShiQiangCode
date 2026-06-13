package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorSalesEntity;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 医生销售额表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-01-18
 */
@DS(DsName.EHP)
public interface DlDoctorSalesMapper extends BaseMapper<DlDoctorSalesEntity> {


    List<DlDoctorSalesEntity> selectResultList(@Param("labelDate") Date labelDate,
                                               @Param("labelTemplate") Integer labelTemplate);

    void insertDoctorSales(@Param("param") DlDoctorSalesEntity dlDoctorSalesEntity);
}
