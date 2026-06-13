package com.drstrong.health.log.config;

import com.drstrong.health.common.utils.IdWorker;
import com.yomahub.tlog.id.TLogIdGenerator;

public class TLogStrongIdGenerator extends TLogIdGenerator {
    @Override
    public String generateTraceId() {
        return IdWorker.getIdStr();
    }

    public static void main(String[] args) {
        System.out.println(new TLogStrongIdGenerator().generateTraceId());
    }
}
