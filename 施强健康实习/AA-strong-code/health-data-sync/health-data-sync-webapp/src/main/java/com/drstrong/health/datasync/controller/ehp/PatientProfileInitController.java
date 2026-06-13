/**
 *
 */
package com.drstrong.health.datasync.controller.ehp;


import cn.hutool.extra.pinyin.PinyinUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.datasync.model.dto.InitPatientProfileBusinessDTO;
import com.drstrong.health.datasync.model.dto.InitPatientProfileSelfDTO;
import com.drstrong.health.datasync.model.dto.SaveOrUpdateProfileSelfDTO;
import com.drstrong.health.datasync.model.vo.PatientProfileBusinessVO;
import com.drstrong.health.datasync.model.vo.PatientProfileSelfInitVO;
import com.drstrong.health.datasync.service.ehp.IPatientProfileService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RequestMapping("inner/init")
@RestController
@Slf4j
public class PatientProfileInitController {

    @Autowired
    private IPatientProfileService patientProfileService;

    @PostMapping("/patientProfile/self/save")
    @ApiOperation(value = "初始化就诊人 保存", httpMethod = "POST")
    public Result<PatientProfileSelfInitVO> initPatientProfileSelfSave(@RequestBody @Valid InitPatientProfileSelfDTO dto) {
        PatientProfileSelfInitVO vo = patientProfileService.initPatientProfileSelfSave(dto);
        log.info("initPatientProfileSelf 处理初始化就诊人结束 vo={}", JSON.toJSONString(vo));
        return Result.success(vo);
    }

    @PostMapping("/patientProfile/self/save/count")
    @ApiOperation(value = "初始化就诊人 查询", httpMethod = "POST")
    public Result<PatientProfileSelfInitVO> initPatientProfileSelfSaveCount(@RequestBody @Valid InitPatientProfileSelfDTO dto) {
        dto.setHandleType(0);
        PatientProfileSelfInitVO vo = patientProfileService.initPatientProfileSelfSave(dto);
        log.info("initPatientProfileSelf 查询需要初始化的就诊人数量结束 vo={}", JSON.toJSONString(vo));
        return Result.success(vo);
    }

    @PostMapping("/patientProfile/self/saveOrUpdate")
    @ApiOperation(value = "就诊人 保存or更新", httpMethod = "POST")
    public Result<PatientProfileSelfInitVO> saveOrUpdatePatientProfileSelf(@RequestBody @Valid SaveOrUpdateProfileSelfDTO dto) {
        PatientProfileSelfInitVO vo = patientProfileService.saveOrUpdatePatientProfileSelf(dto);
        log.info("saveOrUpdatePatientProfileSelf 处理保存或更新就诊人结束 vo={}", JSON.toJSONString(vo));
        return Result.success(vo);
    }

    @PostMapping("/patientProfile/self/saveOrUpdate/clearCache")
    @ApiOperation(value = "就诊人 清除缓存", httpMethod = "POST")
    public Result<Integer> saveOrUpdatePatientProfileSelfClearCache() {
        Integer count = patientProfileService.saveOrUpdatePatientProfileSelfClearCache();
        log.info("saveOrUpdatePatientProfileSelf 清除缓存结束");
        return Result.success(count);
    }

    @PostMapping("/patientProfile/business")
    @ApiOperation(value = "初始化 业务表 就诊人字段", httpMethod = "POST")
    public Result<List<PatientProfileBusinessVO>> initPatientProfileBusiness(@RequestBody @Valid InitPatientProfileBusinessDTO dto) {
        List<PatientProfileBusinessVO> vo = patientProfileService.initPatientProfileBusinessV2(dto);
        log.info("initPatientProfileBusiness 处理初始化业务表 就诊人字段结束 vo={}", JSON.toJSONString(vo));
        return Result.success(vo);
    }

    //查询初始化业务表数据量
    @PostMapping("/patientProfile/business/count")
    @ApiOperation(value = "查询初始化业务表数据量", httpMethod = "POST")
    public Result<List<PatientProfileBusinessVO>> queryInitPatientProfileBusinessCount(@RequestBody @Valid InitPatientProfileBusinessDTO dto) {
        List<PatientProfileBusinessVO> vo = patientProfileService.queryInitPatientProfileBusinessCount(dto);
        log.info("queryInitPatientProfileBusinessCount 查询初始化业务表数据量结束 vo={}", JSON.toJSONString(vo));
        return Result.success(vo);
    }

    public static void main(String[] args) {
        System.out.println(PinyinUtil.getFirstLetter("好好好", ""));
        System.out.println(PinyinUtil.getPinyin("好好好", ""));
    }

}
