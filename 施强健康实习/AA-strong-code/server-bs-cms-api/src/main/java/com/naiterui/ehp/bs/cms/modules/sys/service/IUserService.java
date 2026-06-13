package com.naiterui.ehp.bs.cms.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.vo.UpdatePasswordResponse;

import java.util.List;
import java.util.Set;

/**
 * 系统用户
 */
public interface IUserService extends IService<User> {

    PageVO<User> queryPage(PageParamsVO pageParamsVO, User user);

    /**
     * 查询用户的所有菜单ID
     */
    List<Long> queryAllMenuId(Long userId);

    /**
     * 修改用户
     */
    void update(User user) throws BusinessException;

    /**
     * 修改用户
     */
    void infoUpdate(User user) throws BusinessException;

    /**
     * 修改密码
     */
    UpdatePasswordResponse updatePassword(User user, String password, String newPassword, String code) throws BusinessException;

    Set<String> getPermission(Long userId);

    User loadUserByUsername(String username) throws BusinessException;

    /**
     * 批量获取用户姓名
     * @param list
     * @return
     */
    List<User> userList(List<Long> list);

    void sendValidateMail(User user) throws BusinessException;

    void passwordPre(User user, String code) throws BusinessException;

    void internalLogoutById(List<Long> idList);
}
