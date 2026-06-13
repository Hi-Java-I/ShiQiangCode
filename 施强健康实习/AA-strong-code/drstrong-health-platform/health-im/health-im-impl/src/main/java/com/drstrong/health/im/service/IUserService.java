package com.drstrong.health.im.service;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.imapi.domain.vo.EmUserVO;
import com.easemob.im.server.api.token.Token;
import com.easemob.im.server.model.EMUser;

public interface IUserService {

    /**
     * 初始化注册环信用户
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
     * @param username
     * @return
     */
    CommonResponse<EMUser> getOne(String username, UserTypeEnum type);

    /**
     * 删除一个用户，初始化数据用
     *
     * @param username
     * @return
     */
    CommonResponse initDelete(String username, UserTypeEnum type);

    /**
     * 删除一个用户，如果此用户时群组或者聊天室的群主owner，系统会同时删除这些群组和聊天室。请在操作时进行确认。
     *
     * @param username
     * @return
     */
    CommonResponse delete(String username, UserTypeEnum type);

    /**
     * 根据groupId获取患者的在线状态
     *
     * @param groupId
     * @return
     */
    CommonResponse<EmUserVO> getPatientOnlineInfoWithGroupId(String groupId);

    /**
     * 设置用户昵称
     *
     * @param user
     * @return
     */
    CommonResponse setEmUserNickname(EmUserDTO user);

    /**
     * 更新用户信息 更新参与的所有群聊信息
     * @param user
     * @return
     */
    CommonResponse updateEmUser(EmUserDTO user);
}
