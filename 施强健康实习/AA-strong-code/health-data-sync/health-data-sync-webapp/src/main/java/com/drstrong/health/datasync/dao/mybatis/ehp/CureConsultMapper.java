package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.ConsultFeeConfigEntity;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.ehp.entity.DrMessageConsultChargeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 问诊 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@Mapper
@DS(DsName.EHP)
public interface CureConsultMapper extends BaseMapper<CureConsult> {

    /**
     * 分页查询咨询收费记录（兼容原 SQL 的 limit 1,5000）
     *
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页条数
     * @return 分页结果（包含数据列表和分页信息）
     */
    List<DrMessageConsultChargeEntity> selectByPage(@Param("pageNum") Integer pageNum, @Param("pageSize") Integer pageSize);

    List<DrMessageConsultChargeEntity> listByDoctorIds(@Param("doctorIds") Set<Long> doctorIds);

    List<DrMessageConsultChargeEntity> queryUcIdByDoctorIds(@Param("doctorIds") Set<Long> doctorIds);

    int updateByUcDoctorIdAndUcPatientId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId, @Param("charge") Long charge);

    List<Long> queryUcDoctorIdByIds(@Param("doctorIds") Set<Long> doctorIds);

    List<Long> queryDoctorIdByUcIds(@Param("ucDoctorIds") Set<Long> ucDoctorIds);

    List<DrMessageConsultChargeEntity> queryUcIdByPatientIds(@Param("patientIds") Set<Long> patientIds);

    ConsultFeeConfigEntity selectByAllFile(@Param("entity") ConsultFeeConfigEntity consultFeeConfigEntity);

    void batchInsertConsultFeeConfig(@Param("list") List<ConsultFeeConfigEntity> consultFeeConfigEntity);

    int deleteByUcDoctorIdAndUcPatientId(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    /**
     * 查询需要修复的全局诊费配置
     *
     * @param doctorIds 医生id列表
     * @return 全局诊费配置列表
     */
    List<ConsultFeeConfigEntity> queryNeedRepairGlobalFeeConfig(@Param("ucDoctorIds") Set<Long> doctorIds);

    void deleteByDoctorIds(@Param("ids") List<Long> ids);

    /**
     * 根据医生Id查询老表数据，只取全局诊费
     *
     * @param dbDoctorIdList 数据库中查询到的医生Id列表
     * @return 老表中全局诊费配置列表
     */
    List<DrMessageConsultChargeEntity> queryOldGlobalFeeConfig(@Param("doctorIds") List<Long> dbDoctorIdList);

    /**
     * 根据条件查询符合要求的 consult_fee_config 主键 ID 列表
     *
     * @param minId 主键 ID 最小值（大于该值）
     * @return 符合条件的 ID 列表
     */
    List<Long> selectIdsByCondition(@Param("minId") Long minId, @Param("doctorIds") Set<Long> dbDoctorIdList);

    void deleteConfigByIds(@Param("ids") List<Long> ids);
}
