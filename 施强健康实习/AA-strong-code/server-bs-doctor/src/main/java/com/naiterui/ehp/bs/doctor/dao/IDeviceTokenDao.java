package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DeviceToken;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDeviceTokenDao extends IEntityDao<DeviceToken, Long> {
    
    /**
     * 
     * <根据设备好查询设置信息>
     * 
     * <详细描述>
     *
     * @param token
     * @return DeviceToken <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月29日 下午3:16:25 by chenlin
     */
    DeviceToken findDeviceTokenByToken(String token);

}
