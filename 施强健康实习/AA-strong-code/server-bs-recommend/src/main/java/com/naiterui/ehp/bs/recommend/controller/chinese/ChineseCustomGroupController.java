package com.naiterui.ehp.bs.recommend.controller.chinese;

//import com.drstrong.health.common.model.Result;
//import com.drstrong.health.user.api.UcUserFacade;
//import com.drstrong.health.user.dto.BusinessUserIdDTO;
//import com.drstrong.health.user.vo.UcUserIdVO;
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
@RequestMapping("chinese/custom/group")
@RestController
@Slf4j
@Validated
public class ChineseCustomGroupController {

    @Autowired
    private IChineseCustomGroupService chineseCustomGroupService;
//    @Autowired
//    UcUserFacade ucUserFacade;

    @ApiOperation(value = "添加中医常用方分组")
    @PostMapping("/add")
    public ResponseVO<Boolean> add(@RequestBody @Valid ChineseCustomGroupAddVO addVO) {
        Assert.notNull(addVO.getDoctorId(), "医生ID不能为空");
//        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(addVO.getDoctorId()).build());
//        addVO.setUcDoctorId(ucUserIdVOResult.getData().getUcDoctorId());
        return chineseCustomGroupService.add(addVO);
    }


    @ApiOperation(value = "中医常用方分组列表")
    @GetMapping("/list")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<List<ChineseCustomGroupVO>> list(Long doctorId) {
        Assert.notNull(doctorId, "医生ID不能为空");
        return chineseCustomGroupService.list(doctorId);
    }


}
