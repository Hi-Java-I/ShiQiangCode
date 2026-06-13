package com.drstrong.health.user.controller.api;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.WeChatFacade;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.drstrong.health.user.vo.WxMaJscode2SessionResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Mars
 * @description 微信API控制器
 * @createDate 2021/8/27 10:35
 */
@RestController
@RequestMapping("/user/wechat")
public class WxApiController implements WeChatFacade {

    @Autowired
    private WxApiService wxApiService;

    @Override
    public Result<WxMaJscode2SessionResultVO> code2session(String jsCode) {
        return Result.success(BeanUtil.toBean(wxApiService.getWxUnionId(jsCode), WxMaJscode2SessionResultVO.class));
    }
}
