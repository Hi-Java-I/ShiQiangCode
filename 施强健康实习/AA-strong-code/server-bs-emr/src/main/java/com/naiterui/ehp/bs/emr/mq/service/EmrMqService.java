package com.naiterui.ehp.bs.emr.mq.service;

import com.drstrong.health.common.mq.AutoSupplementMedicalRecordMsg;

public interface EmrMqService {
    void autoSupplementMedicalRecord(AutoSupplementMedicalRecordMsg msg);
}
