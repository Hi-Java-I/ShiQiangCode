package com.naiterui.ehp.bs.cms.modules.app.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.app.entity.BsHospitalDept;
import org.apache.ibatis.annotations.Mapper;


/**
 * <p>
 * 66 医院 部门 关联表 Mapper 接口
 * </p>
 *
 * @author cf
 * @since 2022-09-20
 */
@DS(DsName.EHP)
public interface BsHospitalDeptMapper extends BaseMapper<BsHospitalDept> {

}
