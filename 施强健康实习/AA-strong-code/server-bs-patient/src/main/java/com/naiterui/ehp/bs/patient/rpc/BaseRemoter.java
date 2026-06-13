package com.naiterui.ehp.bs.patient.rpc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.patient.rpc.result.NaiteruiResultTeansfer;

@Service
public abstract class BaseRemoter {
    @Autowired
    protected RemoterConfig remoterConfig;
    @Autowired
    protected NaiteruiResultTeansfer naiteruiResultTeansfer;
}
