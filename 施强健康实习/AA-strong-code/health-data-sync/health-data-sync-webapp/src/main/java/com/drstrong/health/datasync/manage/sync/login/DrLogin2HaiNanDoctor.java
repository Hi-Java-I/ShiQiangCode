package com.drstrong.health.datasync.manage.sync.login;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.manage.sync.BaseSyncManage;
import com.drstrong.health.datasync.model.ehp.entity.Doctor;
import com.drstrong.health.datasync.model.ehp.entity.DrLogin;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDoctor;
import org.springframework.stereotype.Service;

@Service
public class DrLogin2HaiNanDoctor extends BaseSyncManage<DrLogin, Doctor, HaiNanDoctor> {
    public DrLogin2HaiNanDoctor(IService<Doctor> d, IService<HaiNanDoctor> e) {
        super(d, e);
    }
}
