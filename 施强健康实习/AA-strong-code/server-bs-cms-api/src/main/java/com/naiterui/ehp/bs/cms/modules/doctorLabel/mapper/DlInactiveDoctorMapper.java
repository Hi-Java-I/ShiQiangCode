package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlInactiveDoctorEntity;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 不活跃医生表，15天内没有患者扫码关注，且没有新增服务的医生 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2022-01-18
 */
@DS(DsName.EHP)
public interface DlInactiveDoctorMapper extends BaseMapper<DlInactiveDoctorEntity> {
    List<DlInactiveDoctorEntity> selectResultList(@Param("labelDate") Date labelDate,
                                                  @Param("labelTemplate") Integer labelTemplate);

}
