package com.drstrong.health.user.service.log;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.dto.request.AffiliationChangeRequest;
import com.drstrong.health.user.dto.request.InitprojectAffiliationRequest;
import com.drstrong.health.user.entity.AffiliationChangeLog;

import java.util.List;

public interface AffiliationChangeLogService extends IService<AffiliationChangeLog> {

    /**
     * 公共保存方法
     *
     * @param request
     */
    void batchLogAffiliationChange(List<AffiliationChangeRequest> request);

    /**
     * 初始化归属关系日志-项目
     *
     * @param request
     * @return
     */
    String initProjectLogAffiliation(InitprojectAffiliationRequest request);
}
