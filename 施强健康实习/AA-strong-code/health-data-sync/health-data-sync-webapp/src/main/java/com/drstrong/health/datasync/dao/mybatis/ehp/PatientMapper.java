package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.requests.PatientDataRepairRequest;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 病人基础信息-培培 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@DS(DsName.EHP)
public interface PatientMapper extends BaseMapper<Patient> {

    List<Patient> selectPatientsWithPinyin(@Param("startId") Long startId, @Param("endId") Long endId, @Param("ucPatientIds") Set<Long> ucPatientIds);

    List<Patient> listPatientByIdsFromBackUp(@Param("ids") List<Long> ids);

    int updateBySpecifyParam(@Param("needRepairPatient") Patient needRepairPatient);


    /**
     * 分页查询患者
     */
    List<Patient> selectByPage(@Param("limit") int limit);

    List<Long> selectToUpdateUcPatientIds(@Param("limit") int limit);

    /**
     * 根据uc_user_id查询患者
     */
    @Select("SELECT * FROM patient WHERE uc_user_id = #{ucUserId}")
    List<Patient> selectByUcUserId(@Param("ucUserId") Long ucUserId);

    /**
     * 根据用户ID列表查询患者
     */
    List<Patient> selectByUcUserIds(@Param("userIds") List<Long> userIds);

    /**
     * 查询尚未创建就诊人的患者ID
     * 使用NOT EXISTS替代JOIN，性能更好
     */
    List<Long> selectUsersWithoutProfile(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 查询尚未创建就诊人的患者数量（用于进度计算）
     */
    Long countUsersWithoutProfile();

    List<Long> selectUcPatientIdByMaxPatientId(@Param("maxPatientId") Long maxPatientId);

    List<Patient> queryPatientAgeNullByParam(@Param("request") PatientDataRepairRequest patientDataRepairRequest);

    void batchUpdatePatientAge(@Param("patient") Patient needRepairPatient);

    void batchUpdatePatientProfileAge(@Param("patient") Patient needRepairPatient);
}
