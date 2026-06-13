package com.drstrong.health.datasync.manage.sync.login;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.manage.sync.BaseSyncManage;
import com.drstrong.health.datasync.model.ehp.entity.DrLogin;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrLogin;
import org.springframework.stereotype.Component;

@Component
public class DrLogin2HaiNanDrLogin extends BaseSyncManage<DrLogin,DrLogin, HaiNanDrLogin> {
    public DrLogin2HaiNanDrLogin(IService<DrLogin> d, IService<HaiNanDrLogin> e) {
        super(d, e);
    }
}
