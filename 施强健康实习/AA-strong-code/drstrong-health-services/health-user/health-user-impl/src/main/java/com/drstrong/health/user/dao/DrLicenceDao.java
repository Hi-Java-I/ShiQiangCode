package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.DrLicenceEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;


/**
 * <p>
 * 医生证件记录 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-05-19
 */
public interface DrLicenceDao extends BaseMapper<DrLicenceEntity> {
    DrLicenceEntity selectByDoctorIdAndType(@Param("doctorId") Long doctorId, @Param("type") Integer type);

}
