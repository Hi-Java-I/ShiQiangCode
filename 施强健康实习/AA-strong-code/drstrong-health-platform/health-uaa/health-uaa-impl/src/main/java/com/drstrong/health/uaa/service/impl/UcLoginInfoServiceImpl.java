package com.drstrong.health.uaa.service.impl;

import com.drstrong.health.uaa.domain.UcLoginInfo;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.mapper.UcLoginInfoMapper;
import com.drstrong.health.uaa.service.IUcLoginInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 系统访问记录 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-01
 */
@Service
public class UcLoginInfoServiceImpl extends ServiceImpl<UcLoginInfoMapper, UcLoginInfo> implements IUcLoginInfoService {

    @Override
    @Async("asyncServiceExecutor")
    public Boolean asyncSave(UcLoginInfo ucLoginInfo) {
        ucLoginInfo.init();
        return save(ucLoginInfo);
    }

    @Override
    @Async("asyncServiceExecutor")
    public Boolean asyncSave(Long ucUserId, Login login) {
        // 异步保存登录信息
        UcLoginInfo ucLoginInfo = UcLoginInfo.initByLoginAndUserId(login, ucUserId);
        ucLoginInfo.init();
        return save(ucLoginInfo);
    }
}
