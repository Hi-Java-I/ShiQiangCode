package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.DrAppH5Mapper;

/**
 * <pre>app和h版本映射关系持久化接口</pre>
 * @author gongbaoqiang
 * @date 2019/7/15 16:34
 * @since 1.0.0
 */
public interface IDrAppH5MapperDao extends IEntityDao<DrAppH5Mapper, Long> {

    /**
     * <pre>根据app版本号和设备类型查询最新的配置记录</pre>
     * @param appV app版本号
     * @param type 设备类型： 1 android, 2 ios
     * @return
     */
    DrAppH5Mapper findPreByAppVersionAndDeviceTyp(String appV, Integer type);

    /**
     * <pre>
     *     获取最新的一条配置记录，按H5Version倒序取第一条
     * </pre>
     * @return
     */
    DrAppH5Mapper findNewsOne();
}
