package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Login;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import sun.rmi.runtime.Log;

@Mapper
public interface LoginMapper extends BaseMapper<Login> {

    Login findLoginByPhoneNum(@EncryptField @Param("phoneNum") String phoneNum);

    Integer findCountByPhoneNum(@EncryptField @Param("phoneNum") String phoneNum);
}