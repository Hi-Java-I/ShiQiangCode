package com.drstrong.health.uaa.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.uaa.domain.UcUser;

import java.util.List;

/**
 * <p>
 * 用户信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-27
 */
public interface IUcUserService extends IService<UcUser> {
    UcUser selectByMobile(String mobile);

    UcUser selectByMobileAndUnion(String mobile, String unionId);

    UcUser selectByUnionId(String unionId);

    UcUser selectById(Long id);

    /**
     * 根据ID查询权限字符串
     * @param id
     * @return
     */
    List<String> selectPermsById(Long id);

    /**
     * 根据ID查询角色
     * @param id
     * @return
     */
    List<String> selectRoleById(Long id);


    /**
     * 异步保存用户协议结果
     *
     * @return {@link Boolean}
     * @param userId
     * @param userType 用户类型：1患者、2医生、3销售、4医助
     */
    Boolean asyncSaveUserAgreementResult(Long userId, Integer userType);

}
