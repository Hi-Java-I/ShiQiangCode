package com.naiterui.ehp.bs.cms.modules.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.user.vo.ChangeMobileVO;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "用户中心管理")
@RequestMapping("/ucUser")
public class UcUserController {
    @Autowired
    private UcUserFacade ucUserFacade;

    @SysLog("换绑手机")
    @PostMapping("/change-mobile")
    public ResponseEntity<Void> changeMobile(@RequestBody ChangeMobileVO changeMobileVO) {
        Result<Void> result = ucUserFacade.handleChangeMobileForCms(changeMobileVO.getOldMobile(), changeMobileVO.getNewMobile());
        return result.isSuccess() ? ResponseEntity.ok() : ResponseEntity.error(result.getMsg());
    }
}
