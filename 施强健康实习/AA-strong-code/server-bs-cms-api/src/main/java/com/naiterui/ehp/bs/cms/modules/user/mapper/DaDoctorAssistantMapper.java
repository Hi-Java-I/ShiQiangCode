package com.naiterui.ehp.bs.cms.modules.user.mapper;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.DaDoctorAssistant;
import com.naiterui.ehp.bs.cms.modules.user.vo.SimpleDaDoctorAssistantVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 医生助手信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
@DS(DsName.EHP)
public interface DaDoctorAssistantMapper extends BaseMapper<DaDoctorAssistant> {
    @Transactional(readOnly = true)
    Page<DaDoctorAssistantVO> getPage(@Param("page") IPage<DaDoctorAssistantVO> page, @Param("ew") Wrapper<DaDoctorAssistantVO> entityWrapper);

    @Transactional(readOnly = true)
    List<SimpleDaDoctorAssistantVO> selectAll();
}
