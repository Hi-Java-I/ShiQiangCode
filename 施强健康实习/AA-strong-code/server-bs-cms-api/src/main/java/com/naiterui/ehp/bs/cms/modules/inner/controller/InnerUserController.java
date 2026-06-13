package com.naiterui.ehp.bs.cms.modules.inner.controller;


import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zws
 * cms用户
 */
@RequestMapping("/inner/sys/user")
@RestController
@Slf4j
public class InnerUserController {

    @Autowired
    private IUserService userService;

    @PostMapping("/simple/info/batch")
    public ResponseVO<List<SimpleUcUserVO>> simpleInfoByIdList(@RequestBody List<Long> idList) {
        log.info("系统cms用户信息参数:{}", idList);
        List<User> userList = userService.listByIds(idList);
        List<SimpleUcUserVO> simpleUcUserVoList = userList.stream().map(user -> {
            SimpleUcUserVO simpleUcUserVO = new SimpleUcUserVO();
            simpleUcUserVO.setId(user.getId());
            simpleUcUserVO.setErpId(user.getErpId());
            simpleUcUserVO.setRealName(user.getName());
            simpleUcUserVO.setNickname(user.getUsername());
            return simpleUcUserVO;
        }).collect(Collectors.toList());
        return PublicService.returnResponseVO(simpleUcUserVoList);
    }
}
