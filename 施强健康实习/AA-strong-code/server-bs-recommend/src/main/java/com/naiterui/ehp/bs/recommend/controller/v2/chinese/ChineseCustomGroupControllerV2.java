/*
package com.naiterui.ehp.bs.recommend.controller.v2.chinese;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IChineseCustomGroupService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomGroupAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomGroupVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = Tags.CHINESE_CUSTOM_GROUP)
@RequestMapping("test/chinese/custom/group")
@RestController
@Slf4j
@Validated
public class ChineseCustomGroupControllerV2 {

    @Autowired
    private IChineseCustomGroupService chineseCustomGroupService;
    @Autowired
    UcUserFacade ucUserFacade;
    @ApiOperation(value = "添加中医常用方分组")
    @PostMapping("/add")
    public ResponseVO<Boolean> add(@RequestBody @Valid ChineseCustomGroupAddVO addVO) {
        Assert.notNull(addVO.getUcDoctorId(), "医生ID不能为空");
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder()
                .ucDoctorId(addVO.getUcDoctorId())
                .build());
        addVO.setDoctorId(businessUserIdVOResult.getData().getDoctorId());
        return chineseCustomGroupService.add(addVO);
    }


    @ApiOperation(value = "中医常用方分组列表")
    @GetMapping("/list")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<List<ChineseCustomGroupVO>> list(Long ucDoctorId) {
        Assert.notNull(ucDoctorId, "医生ID不能为空");
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder()
                .ucDoctorId(ucDoctorId)
                .build());
        return chineseCustomGroupService.list(businessUserIdVOResult.getData().getDoctorId());
    }


}
*/
