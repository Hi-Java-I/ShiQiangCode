package com.naiterui.ehp.bs.recommend.service.diagnosis;

import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/5/17 14:35
 */
public interface DiagnosisManageService {
    /**
     * 导入西医诊断
     *
     * @author liuqiuyi
     * @date 2023/5/17 14:36
     */
    void importWesternDiagnosis(MultipartFile file, Integer dataVersion) throws Exception;

    /**
     * 将最新版本的西医诊断同步到 es 中
     *
     * @author liuqiuyi
     * @date 2023/5/17 16:26
     */
    Set<Long> westernDiagnosisSyncToEs(Integer needDelOldData, Set<Long> syncIds) throws Exception;

    /**
     * 根据诊断id和名称，去获取最新的诊断信息
     *
     * @author liuqiuyi
     * @date 2023/5/18 19:18
     */
    Map<String, Long> queryLatestWesternDiagnosisByIds(Set<Long> westernDiagnosisIdList);

    /**
     * 根据诊断名称，判断最新的诊断库中是否存在
     * <p>
     * 主要是为了兼容之前一些场景下通过名称查询诊断的场景。。。。之后的新逻辑不推荐根据名称关联
     * </>
     *
     * @author liuqiuyi
     * @date 2023/5/18 19:18
     */
    Set<String> queryLatestWesternDiagnosisByNames(Set<String> westernDiagnosisNameList);


    /**
     * 根据IDs 查询 病症表
     */
    List<DrStandardDiagnosisDTO> selectDrStandardDiagnosisDTOByIds(Collection<Long> ids);

    /**
     * 根据IDs 查询 中医病症表
     */
    List<ChineseDiagnosisDTO> selectChineseDiagnosisDTOByIds(@Param("ids") Collection<Long> ids);

    /**
     * 根据诊断名称模糊查询ID
     *
     * @param diagnosisName
     * @return
     */
    List<Long> selectIdByDiagnosisName(@Param("diagnosisName") String diagnosisName);

}
