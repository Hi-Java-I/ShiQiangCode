package com.naiterui.ehp.bs.doctor.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.domain.Login;
import com.naiterui.ehp.bs.doctor.mapper.LoginMapper;
import com.naiterui.ehp.bs.doctor.service.ILoginMybatisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/16
 */
@Service
public class LoginMybatisServiceImpl extends ServiceImpl<LoginMapper,Login> implements ILoginMybatisService {

    @Autowired
    private LoginMapper loginMapper;

    @Override
    public Login findLoginByPhoneNum(String phoneNum) {
        return loginMapper.findLoginByPhoneNum(phoneNum);
    }

    @Override
    public boolean findCountByPhoneNum(String phoneNum) {
        Integer num = loginMapper.findCountByPhoneNum(phoneNum);
        return num > 0;
    }
}
