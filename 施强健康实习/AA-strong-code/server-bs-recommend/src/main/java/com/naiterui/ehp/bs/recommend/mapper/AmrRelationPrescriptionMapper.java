package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.AmrRelationPrescription;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 预病历-治疗方案关联表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2025-05-14
 */
@Mapper
public interface AmrRelationPrescriptionMapper extends BaseMapper<AmrRelationPrescription> {

    /**
     * 通过子处方编号查询
     *
     * @param serialNumber
     * @return
     */
    AmrRelationPrescription getBySerialNumber(String serialNumber);
}
