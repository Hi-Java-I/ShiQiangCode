package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.BdApprovalProcessEntity;
import com.drstrong.health.datasync.model.ehp.entity.BsUserDoctorEntity;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 省市区表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@DS(DsName.EHP)
public interface BsUserDoctorMapper extends BaseMapper<BsUserDoctorEntity> {

    BdApprovalProcessEntity selectBdApprovalProcessById(@Param("id") Long businessId);

    Long selectIdByErpId(@Param("erpId") String erpId);

    BsUserDoctorEntity selectByDoctorAndBusinessId(@Param("doctorId") Long doctorId, @Param("businessId") Long businessId);

    BsUserDoctorEntity selectDisabledRelation(@Param("doctorId") Long doctorId, @Param("businessId") Long businessId);
    BsUserDoctorEntity selectStatusDisabledRelation(@Param("doctorId") Long doctorId, @Param("businessId") Long businessId);
}
