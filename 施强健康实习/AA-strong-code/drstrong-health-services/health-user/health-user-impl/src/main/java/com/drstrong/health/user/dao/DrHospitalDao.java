package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.DrHospitalEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 医院表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-24
 */
public interface DrHospitalDao extends BaseMapper<DrHospitalEntity> {

    String getHospitalNameById(Integer id);

    List<DrHospitalEntity> getHospitalNameByIds(List<Integer> ids);
}
