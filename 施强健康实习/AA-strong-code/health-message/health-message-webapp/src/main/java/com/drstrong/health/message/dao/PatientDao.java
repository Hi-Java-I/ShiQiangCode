package com.drstrong.health.message.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.message.entity.PatientEntity;
import com.drstrong.health.message.model.response.dto.PatientCancelDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/28
 */
@Mapper
public interface PatientDao extends BaseMapper<PatientEntity> {

    /**
     * 获取患者关注公众号数量
     */
    Integer getSubscribe(@Param("userId") Long userId);

    List<PatientCancelDTO> findAll(@Param("agencyId") Integer agencyId);

    void updateCancel(@Param("openId") String openId,@Param("cancel") int cancel);
}
