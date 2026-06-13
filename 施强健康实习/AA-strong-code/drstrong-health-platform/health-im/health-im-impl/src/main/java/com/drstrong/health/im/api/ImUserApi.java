package com.drstrong.health.im.api;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.service.IUserService;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.imapi.domain.vo.EmUserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Api(tags = "服务间rpc接口-环信用户管理")
@RequestMapping("/im/inner/chat-users")
@RestController
public class ImUserApi {

    @Autowired
    IUserService userService;

    /**
     * 注册环信用户
     * @param user
     * @return
     */
    @RequestMapping(value = "/register",method = RequestMethod.POST)
    @ApiOperation(value = "注册环信用户",httpMethod = "POST")
    public CommonResponse registerEmUser(@RequestBody EmUserDTO user){
        return userService.register(user);
    }

    /**
     * 修改用户姓名
     * @param user
     * @return
     */
    @RequestMapping(value = "/update-name",method = RequestMethod.POST)
    @ApiOperation(value = "修改环信用户姓名及头像",httpMethod = "POST")
    public CommonResponse updateEmUser(@RequestBody @Valid EmUserDTO user){
        return userService.updateEmUser(user);
    }

    /**
     * 删除一个用户
     * @param userId
     * @return
     */
    @RequestMapping(value = "/delete/{userId}",method = RequestMethod.POST)
    @ApiOperation(value = "删除用户",httpMethod = "DELETE")
    public CommonResponse deleteUser(@PathVariable("userId") String userId, @PathVariable("userType")UserTypeEnum userType){
        return userService.delete(userId, userType);
    }

    /**
     * 根据groupId获取患者的在线状态
     *
     * @param groupId
     * @return
     */
    @RequestMapping(value = "/status/{groupId}",method = RequestMethod.GET)
    @ApiOperation(value = "根据groupId获取患者的在线状态",httpMethod = "GET")
    public CommonResponse<EmUserVO> getPatientOnlineInfoWithGroupId(@PathVariable("groupId") String groupId){
        return userService.getPatientOnlineInfoWithGroupId(groupId);
    }

    /**
     * 设置环信用户昵称
     * @param user
     * @return
     */
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    @ApiOperation(value = "设置环信用户名称",httpMethod = "POST")
    public CommonResponse setEmUserNickname(@RequestBody EmUserDTO user){
        return userService.setEmUserNickname(user);
    }
}
