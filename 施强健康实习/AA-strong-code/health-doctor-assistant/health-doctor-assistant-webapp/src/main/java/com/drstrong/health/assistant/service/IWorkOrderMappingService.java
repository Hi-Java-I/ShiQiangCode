package com.drstrong.health.assistant.service;

import java.util.List;
import java.util.Map;

public interface IWorkOrderMappingService {
    Map<String, List<Integer>> getWorkOrderListByType();
}
