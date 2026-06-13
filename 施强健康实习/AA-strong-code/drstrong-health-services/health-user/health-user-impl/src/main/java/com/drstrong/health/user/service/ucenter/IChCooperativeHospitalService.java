package com.drstrong.health.user.service.ucenter;

import com.drstrong.health.user.entity.ChCooperativeHospitalEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 合作医院账户信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-04-11
 */
public interface IChCooperativeHospitalService extends IService<ChCooperativeHospitalEntity>, IUcCenterService {
    ChCooperativeHospitalEntity selectByUcUserId(Long ucUserId);

    ChCooperativeHospitalEntity selectByUserName(String username);
}
