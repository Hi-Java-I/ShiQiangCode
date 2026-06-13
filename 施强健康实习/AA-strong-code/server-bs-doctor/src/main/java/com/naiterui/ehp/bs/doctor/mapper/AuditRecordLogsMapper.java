package com.naiterui.ehp.bs.doctor.mapper;


import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.AuditRecordLogs;
import com.naiterui.ehp.bs.doctor.vo.record.RecordExportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/13
 */
@Mapper
public interface AuditRecordLogsMapper extends BaseMapper<AuditRecordLogs> {


    List<RecordExportVO> getAllAuditRecordLogs(@Param("startDate") DateTime startDate, @Param("statusList") List<Integer> exportStatus);

    Long getId(@Param("doctorId") Long doctorId, @Param("auditType") Integer code);
}
