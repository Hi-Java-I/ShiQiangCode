package com.naiterui.ehp.bs.recommend.controller.diagnosis;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.recommend.dto.diagnosis.WesternDiagnosisSyncToEsDTO;
import com.naiterui.ehp.bs.recommend.service.diagnosis.DiagnosisManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Set;

/**
 * 诊断管理的相关功能
 * <p>
 * 之前的诊断管理散落在不同的方法中，本次 ICD-10 升级将相关方法全部收拢
 * </>
 *
 * @author liuqiuyi
 * @date 2023/5/17 14:26
 */
@Slf4j
@RequestMapping("/diagnosis/manage")
@RestController
public class DiagnosisManageController {

    @Resource
    DiagnosisManageService diagnosisManageService;

    /**
     * 通过文件导入的方式增加诊断
     *
     * @param dataVersion 数据版本号，请见
     * @param file        导入的文件
     * @author liuqiuyi
     * @date 2023/5/17 14:29
     */
    @PostMapping("/import-western-diagnosis")
    public Result<Void> importWesternDiagnosis(@RequestParam("file") MultipartFile file, Integer dataVersion) throws Exception {
        log.info("import western diagnosis ,file names {} ,dataVersion:{} ", file.getOriginalFilename(), dataVersion);
        diagnosisManageService.importWesternDiagnosis(file, dataVersion);
        log.info("import western diagnosis success");
        return Result.success();
    }

    /**
     * 将最新版本的西医诊断同步到 es
     * <p>
     * westernDiagnosisSyncToEsDTO.needDelOldData 是否需要删除老数据，用于重复导入的场景
     * westernDiagnosisSyncToEsDTO.syncIds        手动指定需要导入的诊断id，用于失败的场景下，单独导入某一部分数据
     * </>
     *
     * @author liuqiuyi
     * @date 2023/5/17 16:25
     */
    @PostMapping("/western-diagnosis/sync-to-es")
    public Result<Set<Long>> westernDiagnosisSyncToEs(@RequestBody WesternDiagnosisSyncToEsDTO westernDiagnosisSyncToEsDTO) throws Exception {
        log.info("start sync western diagnosis to es,param:{}", JSONUtil.toJsonStr(westernDiagnosisSyncToEsDTO));
        Set<Long> failDiagnosisIds = diagnosisManageService.westernDiagnosisSyncToEs(westernDiagnosisSyncToEsDTO.getNeedDelOldData(), westernDiagnosisSyncToEsDTO.getSyncIds());
        log.info("start sync western diagnosis to es success");
        return Result.success(failDiagnosisIds);
    }
}
