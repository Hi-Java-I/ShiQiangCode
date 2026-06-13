package com.drstrong.health.uaa.service;

import com.drstrong.health.uaa.domain.ChCooperativeHospital;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 合作医院账户信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-04-09
 */
public interface IChCooperativeHospitalService extends IService<ChCooperativeHospital> {

    ChCooperativeHospital selectByUserName(String userName);

}
