package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.dto.TemplateVersionDTO;
import com.drstrong.health.user.entity.ContractAgreementTemplateEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
@Mapper
public interface ContractAgreementTemplateDao extends BaseMapper<ContractAgreementTemplateEntity> {

    List<TemplateVersionDTO> getAllTemplateVersionByType(@Param("type") Integer type);
}
