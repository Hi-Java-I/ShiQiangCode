package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.dto.HelperBindInfoDTO;
import com.drstrong.health.user.entity.DhDoctorHelperEntity;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 医生辅助账号信息表 Mapper 接口
 * </p>
 *
 * @author zzw
 * @since 2023-07-26
 */
@Mapper
public interface DhDoctorHelperMapper extends BaseMapper<DhDoctorHelperEntity> {

    /**
     * 根据手机批量查询辅助号是否绑定医生，0:未绑定，1:已绑定，null:未注册
     * @param phones
     * @return
     */
    List<HelperBindInfoDTO> queryIfBindDoctorByPhones(List<String> phones);


    List<DoctorHelperInfoVO> queryHelperInfoByUcDoctorId(@Param("ucDoctorId")Long ucDoctorId);
}
