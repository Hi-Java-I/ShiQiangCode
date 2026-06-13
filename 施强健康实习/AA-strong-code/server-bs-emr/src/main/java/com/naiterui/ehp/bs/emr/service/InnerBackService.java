package com.naiterui.ehp.bs.emr.service;

import java.time.LocalDateTime;
import java.util.List;

public interface InnerBackService {
    Integer fixPatientDisease(LocalDateTime starTimePram, LocalDateTime endTimePram, List<String> ids, Integer isUpdate);
}
