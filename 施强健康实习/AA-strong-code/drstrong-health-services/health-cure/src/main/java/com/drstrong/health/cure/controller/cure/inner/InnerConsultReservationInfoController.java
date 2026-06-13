package com.drstrong.health.cure.controller.cure.inner;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.doctorassistant.CallInfoVO;
import com.drstrong.health.common.vo.cure.ConsultReservationInfoVO;
import com.drstrong.health.cure.service.IConsultReservationInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/12/15 14:42
 * @ClassName: InnerConsultReservationInfoController
 * @Description : 咨询预约管理内部接口
 */
@RestController
@RequestMapping("/inner/cure/consult-reservation")
@Api(tags = "咨询预约管理")
public class InnerConsultReservationInfoController {

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    @ApiOperation("电话咨询获取通话信息")
    @PostMapping("/getCallInfoVOMap")
    public Result<Map<Long, CallInfoVO>> getCallInfoVOMap(@RequestBody List<Long> consultIdList) {
        return Result.success(consultReservationInfoService.getCallInfoVOMap(consultIdList));
    }

    @ApiOperation("批量获取咨询预约信息")
    @PostMapping("/getByConsultIds")
    public Result<List<ConsultReservationInfoVO>> getByConsultIds(@RequestBody List<Long> consultIds) {
        return Result.success(BeanUtil.copyToList(consultReservationInfoService.getByConsultIds(consultIds), ConsultReservationInfoVO.class));
    }
}
