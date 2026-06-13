package com.naiterui.ehp.bs.recommend.controller.medication;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;

/**
 * 爱签电子签名-控制层
 *
 * @author guoyongxiang
 * @date 2019-07-24 19:54
 * @since 1.0.0
 */
@RequestMapping("esign/acsign")
@RestController
public class AcsignController {

    @Autowired
    private IESignAcSignService eSignAcSignService;

    /**
     * 获取修改签署密码页面链接地址(链接有效期30分钟)
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     */

    @GetMapping("password/modify")
    public ResponseVO<String> getModifyPasswordLink(Long doctorId) throws BusinessException {
        String link = eSignAcSignService.getModifyPasswordLink(doctorId);
        return PublicService.returnResponseVO(link);
    }
}
