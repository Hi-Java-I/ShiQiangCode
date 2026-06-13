package com.naiterui.ehp.bs.cms.modules.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.RecordLog;
import org.springframework.transaction.annotation.Transactional;

/**
 * <pre>
 *  医生备案日志
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-06-10 14:26
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface RecordLogMapper extends BaseMapper<RecordLog> {
    @Transactional(readOnly = true)
    List<RecordLog> getByDoctorId(@Param("doctorId") Long doctorId);
}
