package com.naiterui.ehp.bs.recommend.controller.inner;

import javax.validation.constraints.NotEmpty;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IBuyNoticeService;

/**
 * @author guoyongxiang
 * @date 2020/6/5 17:23
 * @since 1.0.0
 */
@RequestMapping("inner/notice")
@RestController
public class InnerBuyNoticeController {

    @Autowired
    private IBuyNoticeService buyNoticeService;

    @RequestMapping("unbuy")
    public ResponseVO<Void> unbuyNotice(@NotEmpty Long recomId, @RequestParam(defaultValue = "1") Integer times) throws BusinessException {
        buyNoticeService.unbuyNotice(recomId, times);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
}
