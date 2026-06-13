package com.drstrong.health.assistant.service.impl;

import com.drstrong.health.assistant.dao.WorkOrderServiceMappingMapper;
import com.drstrong.health.assistant.entity.WorkOrderServiceMappingEntity;
import com.drstrong.health.assistant.service.IWorkOrderMappingService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WorkOrderMappingServiceImpl implements IWorkOrderMappingService {

    @Resource
    private WorkOrderServiceMappingMapper workOrderServiceMappingMapper;

    @Override
    public Map<String, List<Integer>> getWorkOrderListByType() {
        List<WorkOrderServiceMappingEntity> workOrderServiceMappingEntities = workOrderServiceMappingMapper.selectList(null);
        //分组存入
        Map<String, List<Integer>> workOrderServiceMap = workOrderServiceMappingEntities.stream()
                .collect(Collectors.groupingBy(
                        w -> getServiceKey(w.getServiceObjectives(), w.getServiceProvider()),
                        Collectors.mapping(WorkOrderServiceMappingEntity::getWorkOrderType, Collectors.toList())
                ));
        // 确保空值情况
        workOrderServiceMap.putIfAbsent("bdServiceDoctor", new ArrayList<>());
        workOrderServiceMap.putIfAbsent("bdServicePatient", new ArrayList<>());
        workOrderServiceMap.putIfAbsent("daServiceDoctor", new ArrayList<>());
        workOrderServiceMap.putIfAbsent("daServicePatient", new ArrayList<>());
        return workOrderServiceMap;
    }

    private String getServiceKey(int serviceObjectives, int serviceProvider) {
        if (serviceObjectives == 1 && serviceProvider == 1) {
            return "bdServiceDoctor";
        } else if (serviceObjectives == 2 && serviceProvider == 1) {
            return "bdServicePatient";
        } else if (serviceObjectives == 1 && serviceProvider == 2) {
            return "daServiceDoctor";
        } else if (serviceObjectives == 2 && serviceProvider == 2) {
            return "daServicePatient";
        }
        return "";
    }
}
