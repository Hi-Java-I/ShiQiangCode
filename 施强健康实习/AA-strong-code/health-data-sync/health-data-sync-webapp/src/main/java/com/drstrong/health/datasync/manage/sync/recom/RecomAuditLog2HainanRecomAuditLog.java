package com.drstrong.health.datasync.manage.sync.recom;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.manage.sync.BaseSyncManage;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanRecomAuditLog;
import org.springframework.stereotype.Component;

@Component
public class RecomAuditLog2HainanRecomAuditLog extends BaseSyncManage<RecomAuditLog,RecomAuditLog, HaiNanRecomAuditLog> {
    public RecomAuditLog2HainanRecomAuditLog(IService<RecomAuditLog> d, IService<HaiNanRecomAuditLog> e) {
        super(d, e);
    }
}
