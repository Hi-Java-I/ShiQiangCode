package com.drstrong.health.im.manager;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.easemob.im.server.api.token.Token;
import com.easemob.im.server.model.EMUser;

public interface ImUserManager {

    /**
     * 初始化用注册环信用户
     *
     * @param emUser
     * @return
     */
    CommonResponse initRegister(EmUserDTO emUser);

    /**
     * 注册环信用户
     *
     * @param emUser
     * @return
     */
    CommonResponse register(EmUserDTO emUser);

    /**
     * 根据用户名和密码获取环信token
     *
     * @param emUser
     * @return
     */
    CommonResponse<Token> getToken(EmUserDTO emUser);

    /**
     * 获取 IM 用户
     * @param userId
     * @return
     */
    CommonResponse<EMUser> getOne(String userId, UserTypeEnum type);

    /**
     * 删除一个用户，初始化数据用
     *
     * @param userId
     * @return
     */
    CommonResponse initDelete(String userId, UserTypeEnum type);

    /**
     * 删除一个用户，如果此用户时群组或者聊天室的群主owner，系统会同时删除这些群组和聊天室。请在操作时进行确认。
     *
     * @param userId
     * @return
     */
    CommonResponse delete(String userId, UserTypeEnum type);

    /**
     *获取用户在线状态
     *
     * @param userId
     * @return
     */
    Boolean getUserOnlineStatus(String userId, UserTypeEnum type);
}
