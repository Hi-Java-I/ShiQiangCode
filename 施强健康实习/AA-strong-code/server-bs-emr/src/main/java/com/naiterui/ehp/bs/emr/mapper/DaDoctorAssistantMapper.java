package com.naiterui.ehp.bs.emr.mapper;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.naiterui.ehp.bs.emr.entity.mysql.DaDoctorAssistant;
import org.apache.ibatis.annotations.Mapper;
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
@Mapper
public interface DaDoctorAssistantMapper extends BaseMapper<DaDoctorAssistant> {

}
