package com.naiterui.ehp.bs.recommend.mapper;

import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecomAuditLogMapper {

    /**
     * 批量插入审核记录
     *
     * @param recomAuditLogs
     */
    void batchSaveAuditLog(@Param("auditLogs")List<RecomAuditLog> recomAuditLogs);

}
