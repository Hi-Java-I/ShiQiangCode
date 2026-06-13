package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.drstrong.health.user.controller.dataInitialization.UcUserDTO;
import com.drstrong.health.user.entity.UcUserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Mars
 * @description 用户中心Dao
 * @date 2021-08-26 20:02:52
 */
@Mapper
public interface UcUserDao extends BaseMapper<UcUserEntity> {

    void deleteUcUser();

    UcUserEntity selectByMobile(@EncryptField String mobile);

    UcUserEntity selectByUnionId(String unionId);

    UcUserEntity selectByErpId(String erpId);

    UcUserEntity selectById(Long id);

    Long selectIdByMobile(@EncryptField String mobile);

    Long selectIdByUnionId(String unionId);

    String selectMobileById(Long id);

    Integer updatePasswordById(Long userId, String password);

    void updateUcDoctorIdForBusinessData(@Param("tableName") String tableName);

    void updateUcPatientIdForBusinessData(@Param("tableName") String tableName);

    void updateUcPatientIdForBusinessDataByUserId(@Param("tableName") String tableName);

    void resetUcUserIdForBusinessData(@Param("tableName") String tableName);

    Integer existsByUnionId(@Param("unionId") String unionId);

    Integer deleteById(Long id);

    List<UcUserDTO> getList();

}

