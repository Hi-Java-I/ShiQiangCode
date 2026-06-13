package com.drstrong.health.datasync.controller;

import com.drstrong.health.datasync.service.data.HainanDoctorInfoSynHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/inner/data-sync/doctor")
public class HaiNanSynDoctorController {

    @Autowired
    private HainanDoctorInfoSynHandler handler;

    @PostMapping("/hainan/infos/syn")
    public void hainanDoctorInfoSyn(@RequestBody Set<Long> doctorIds) {

        handler.hainanDoctorInfoSyn(doctorIds);
    }

}
