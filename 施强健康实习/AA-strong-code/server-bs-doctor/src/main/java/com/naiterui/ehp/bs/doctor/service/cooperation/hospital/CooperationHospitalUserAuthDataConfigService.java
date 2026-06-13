package com.naiterui.ehp.bs.doctor.service.cooperation.hospital;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalUserAuthDataConfigDO;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 14:31
 * @author Administrator
 */
public interface CooperationHospitalUserAuthDataConfigService extends IService<CooperationHospitalUserAuthDataConfigDO> {

    /**
     * 根据ucUserId获取配置列表
     * @param ucUserId 乐桃用户id
     * @return List<CooperationHospitalUserAuthDataConfigDO>
     */
    List<CooperationHospitalUserAuthDataConfigDO> getUserAuthDataConfigList(Long ucUserId);

    /**
     * 根据ucUserIdList集合获取对应的配置列表
     * @param ucUserIdList
     * @return List<CooperationHospitalUserAuthDataConfigDO>
     */
    List<CooperationHospitalUserAuthDataConfigDO> getUserAuthDataConfigList(List<Long> ucUserIdList);

    /**
     * 删除配置的数据权限i
     * @param loginUserId 当前用户id
     * @param ucUserIdList 乐桃用户id集合
     */
    void deleteUserAuthDataConfig(Long loginUserId, List<Long> ucUserIdList);

    /**
     * 根据条件获取对应的配置列表
     * @param configTypeList 合作类型
     * @param configIdList 配置主键id
     * @return List<CooperationHospitalUserAuthDataConfigDO>
     */
    List<CooperationHospitalUserAuthDataConfigDO> getUserAuthDataConfigList(List<Integer> configTypeList, List<Long> configIdList);
}
