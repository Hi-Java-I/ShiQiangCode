package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorConRateEntity;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 跑方率高医生，上个月转化率低于30% Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-01-18
 */
@DS(DsName.EHP)
public interface DlDoctorConRateMapper extends BaseMapper<DlDoctorConRateEntity> {
    List<DlDoctorConRateEntity> selectResultList(@Param("labelDate") Date labelDate,
                                                 @Param("labelTemplate") Integer labelTemplate);

    void insertDoctorSales(@Param("param") DlDoctorConRateEntity dlDoctorConRateEntity);
}
