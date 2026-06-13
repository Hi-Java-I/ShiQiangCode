package com.drstrong.health.datasync.service.hainanehp.mongo;


import com.drstrong.health.datasync.model.hainanehp.mongo.HaiNanImGroup;

public interface HaiNanImGroupMongoService {

    void saveOrUpdateImGroup(HaiNanImGroup imGroup);
}
