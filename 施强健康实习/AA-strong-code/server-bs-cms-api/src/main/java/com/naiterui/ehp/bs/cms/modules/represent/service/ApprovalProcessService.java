package com.naiterui.ehp.bs.cms.modules.represent.service;

import java.util.Set;

/**
 * @author liping
 * @since 2023/2/21
 */
public interface ApprovalProcessService {

    /**
     * 获取审核中的医生set集合
     * @return
     */
    Set<Long> getApprovalBindingDoctorSet();

}
