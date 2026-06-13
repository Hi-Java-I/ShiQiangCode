package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.Login;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/16
 */
public interface ILoginMybatisService extends IService<Login> {

    Login findLoginByPhoneNum(String phoneNum);

    boolean findCountByPhoneNum(String phoneNum);
}
