package com.naiterui.ehp.bs.cms.modules.file.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.file.entity.DoctorResourceFile;

/**
 * <p>
 * 医生端资源文件 Mapper 接口
 * </p>
 *
 * @author lx
 * @since 2023-01-03
 */
@DS(DsName.EHP)
public interface DoctorResourceFileMapper extends BaseMapper<DoctorResourceFile> {

}
