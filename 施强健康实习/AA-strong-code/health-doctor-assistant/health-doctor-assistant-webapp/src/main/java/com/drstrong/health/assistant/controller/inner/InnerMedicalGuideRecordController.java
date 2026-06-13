package com.drstrong.health.assistant.controller.inner;

import com.drstrong.health.assistant.model.dto.SaveMedicalGuideRecordDTO;
import com.drstrong.health.assistant.service.IMedicalGuideRecordService;
import com.drstrong.health.common.model.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 患者导诊咨询记录
 * @since 2024/11/26
 */
@RestController
@RequestMapping("/inner/medicalGuideRecord")
public class InnerMedicalGuideRecordController {

    @Resource
    private IMedicalGuideRecordService medicalGuideRecordService;

    /**
     * 保存患者导诊咨询记录
     */
    @PostMapping("/insert")
    public Result<Void> insert(@RequestBody SaveMedicalGuideRecordDTO saveMedicalGuideRecordDTO) {
        medicalGuideRecordService.insert(saveMedicalGuideRecordDTO);
        return Result.success();
    }

}
