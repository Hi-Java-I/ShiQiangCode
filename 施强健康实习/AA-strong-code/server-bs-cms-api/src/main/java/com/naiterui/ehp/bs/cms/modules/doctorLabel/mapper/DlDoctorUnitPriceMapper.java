package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorUnitPriceEntity;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 枪手医生，上个月，客单价≥2000的医生 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-01-18
 */
@DS(DsName.EHP)
public interface DlDoctorUnitPriceMapper extends BaseMapper<DlDoctorUnitPriceEntity> {
    List<DlDoctorUnitPriceEntity> selectResultList(@Param("labelDate") Date labelDate,
                                                   @Param("labelTemplate") Integer labelTemplate);
}
