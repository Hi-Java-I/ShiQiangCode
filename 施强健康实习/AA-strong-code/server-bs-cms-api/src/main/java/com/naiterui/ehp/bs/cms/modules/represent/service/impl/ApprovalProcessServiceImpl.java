package com.naiterui.ehp.bs.cms.modules.represent.service.impl;

import com.naiterui.ehp.bs.cms.modules.represent.mapper.ApprovalProcessMapper;
import com.naiterui.ehp.bs.cms.modules.represent.service.ApprovalProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author liping
 * @since 2023/2/21
 */
@Service
@Slf4j
public class ApprovalProcessServiceImpl implements ApprovalProcessService {

    @Autowired
    private ApprovalProcessMapper approvalProcessMapper;

    @Override
    public Set<Long> getApprovalBindingDoctorSet() {
        Set<Long> doctorIdSet = new HashSet<>();
        List<String> doctorIds = approvalProcessMapper.getDoctorIds(0, 0);
        if (!doctorIds.isEmpty()) {
            doctorIds.forEach(l -> {
                String[] doctorIdsArray = l.split(",");
                for (String doctorId : doctorIdsArray) {
                    doctorIdSet.add(Long.parseLong(doctorId));
                }
            });
        }
        return doctorIdSet;
    }

}
