package com.drstrong.health.datasync.dao.mybatis.ehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.DrLicence;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DS(DsName.EHP)
public interface DrLicenceMapper extends BaseMapper<DrLicence> {

}
