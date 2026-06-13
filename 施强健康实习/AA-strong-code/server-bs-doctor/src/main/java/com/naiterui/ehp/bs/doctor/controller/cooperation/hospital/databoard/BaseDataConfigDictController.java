package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.databoard;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.BaseDataDictVO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigDictFacade;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;
import cn.strong.common.base.Result;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/2
 * Time: 9:26
 * @author Administrator
 */
@Slf4j
@RestController
@RequestMapping("/cooperation/databoard")
@Validated
public class BaseDataConfigDictController {
    @Resource
    private CooperationHospitalConfigDictFacade cooperationHospitalConfigDictFacade;

    @ApiOperation("数据字典列表")
    @GetMapping("/dataDict/list")
    @ResponseBody
    public Result<List<BaseDataDictVO>> getBaseDataConfigDictList(@NotNull(message = "字典类型不能为空") String dictType){
       return Result.ok(cooperationHospitalConfigDictFacade.getBaseDataDictList(dictType));
    }
}
