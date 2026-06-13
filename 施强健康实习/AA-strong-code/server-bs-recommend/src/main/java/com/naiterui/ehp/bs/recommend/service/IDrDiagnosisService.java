package com.naiterui.ehp.bs.recommend.service;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.QueryDiagnosisRationalityReq;
import com.drstrong.health.common.vo.ConvertDiagnosisDataVO;
import com.drstrong.health.common.vo.DiagnosisRationalityResponse;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.bo.recommend.PatientInfoAndDiagnosisBO;
import com.naiterui.ehp.bp.utils.sort.ABCUtil;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.ActivityDiagnosisVO;
import org.springframework.web.multipart.MultipartFile;

import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.ThirdDiagnosisSyncVO;
import com.naiterui.ehp.bs.recommend.vo.param.CommonDiagnosisVO;

/**
 * 自定义诊断服务
 *
 * @author chenlin
 */
public interface IDrDiagnosisService {

    List<DrStandardDiagnosis> findStandardByIds(Set<Long> idSet);

    /**
     * 保存导入的标准诊断
     *
     * @param file
     *
     * @throws Exception
     */
    void saveImportFile(MultipartFile file) throws Exception;

    /**
     * 常用诊断库(自定义诊断+标准诊断)使用更新
     * IDrDiagnosisService.updateCommonDiagnosis()
     *
     * @param doctorId
     * @param diagnosisList
     *
     * @return
     *
     * @throws BusinessException
     * @Author chenlin
     * @Date 2017年8月15日
     * @since 1.0.0
     */
    List<DiagnosisVO> updateCommonDiagnosis(Long doctorId, List<String> diagnosisList) throws BusinessException;

    /**
     * IDrDiagnosisService.findCommonDiagnosis()
     *
     * @param doctorId
     * @param chineseMedicine
     *
     * @return
     *
     * @throws Exception
     * @Author chenlin
     * @Date 2017年7月31日
     * @since 1.0.0
     */
    CommonDiagnosisVO findCommonDiagnosis(Long doctorId, Integer chineseMedicine) throws Exception;


    /**
     * 获取非标准诊断
     *
     * @param diagnosisList
     *
     * @return
     *
     * @throws BusinessException
     */
    RecomDiagnosisBO getStandardDiagnosis(List<String> diagnosisList) throws BusinessException;

    List<DiagnosisBO> getDiagnosisByNames(List<String> diagnosis);


    List<DiagnosisBO> findByRecommendId(Long recommendId);

    List<DiagnosisBO> getDiagnosisByNamesChinese(List<String> diagnosis);

    List<DiagnosisBO> findLastDiagnosisList(Long doctorId, Long patientId, Integer ifChinese);

    List<DiagnosisBO> findLastDiagnosisListPatientMerge(Long doctorId, Long patientId, Integer ifChinese, Long patientProfileId);

    /**
     * 更新所有的标准库索引
     *
     * @return
     */
    long createStardandDiagnosisIndex() throws IOException;


    /**
     * 根据关键字搜索诊断
     *
     * @param doctorId
     * @param key
     * @param skuIds
     * @param paramVo
     *
     * @return
     */
    PageVO<DiagnosisVO> searchDiagnosisList(Long doctorId, String key, List<Long> skuIds, PageParamVO paramVo);

    /**
     * 诊断同步
     *
     * @param vo
     *
     * @return
     */
    Integer sync(List<ThirdDiagnosisSyncVO> vo);

    /**
     * 获取医生的最后一次诊断信息和处方中的患者信息
     *
     * @param doctorId    医生id
     * @param ucPatientId 账户中心的患者id
     * @param ifChinese   是否是中药
     * @return 患者的信息和诊断信息
     * @author liuqiuyi
     * @date 2022/5/27 11:35
     */
    PatientInfoAndDiagnosisBO findLastDiagnosisListAndPatientInfo(Long doctorId, Long ucPatientId, Integer ifChinese, Integer businessType);


    /**
     * 获取医生的最后一次诊断信息和处方中的患者信息
     *
     * @param doctorId    医生id
     * @param ucPatientId 账户中心的患者id
     * @param ifChinese   是否是中药
     * @param patientProfileId   就诊人id
     * @return 患者的信息和诊断信息
     * @author liuqiuyi
     * @date 2022/5/27 11:35
     */
    PatientInfoAndDiagnosisBO findLastDiagnosisListAndPatientInfoV2(Long doctorId, Long ucPatientId, Integer ifChinese, Integer businessType, Long patientProfileId);

    /**
     * 获取处方用法用量
     * @param doctorId
     * @param patientId
     * @param recomType
     * @return
     * @throws BusinessException
     */
    UsageBO findLastRecomUsage(Long doctorId,Long patientId, Integer recomType) throws BusinessException;


    List<DiagnosisBO> getChineseDiagnosisByIds(List<Long> diagnosisIds);

    /**
     * 批量保存诊断信息
     *
     * @author liuqiuyi
     * @date 2023/5/17 15:50
     */
    void batchSaveWesternDiagnosis(List<DrStandardDiagnosis> drStandardDiagnosisList);

    /**
     * 根据版本号查询最新的西医诊断
     *
     * @author liuqiuyi
     * @date 2023/5/17 17:15
     */
    List<DrStandardDiagnosis> queryByDataVersion(Integer dataVersion);

    /**
     * 根据名称查询最新的诊断信息
     *
     * @author liuqiuyi
     * @date 2023/5/17 17:15
     */
    List<DrStandardDiagnosis> queryLatestDiagnosisByName(Set<String> oldDiagnosisNameList);

    /**
     * 根据名称查询所有的诊断，不区分新老版本的数据
     *
     * @author liuqiuyi
     * @date 2023/5/25 1:36
     */
    List<DrStandardDiagnosis> queryAllByName(Set<String> nameList);

    /**
     * 临观诊断列表接口（按照字母排序）
     * @return
     */
    List<ABCUtil.ABCVO<ActivityDiagnosisVO>> getAllActivityDiagnosisList(Long doctorId, Boolean historyFlag) throws Exception;

    /**
     * 诊断搜索接口
     * @param doctorId
     * @param diagnosisName
     * @return
     */
    List<ActivityDiagnosisVO> searchActivityDiagnosis(Long doctorId, String diagnosisName, Boolean historyFlag);

    PageResult<Diagnosis> searchDiagnosis(String keyword, Integer chineseMedicine, PageParamVO paramVO);

    Map<Date, List<com.drstrong.health.common.vo.recom.DiagnosisVO>> recentDiagnosisInfo(Long ucDoctorId, Long ucPatientId);

    List<DiagnosisVO> selectAllList(List<String> keyList);

    Map<Long, com.drstrong.health.common.vo.recom.DiagnosisVO> queryDiagnosisMapByIdList(List<Long> idList);

    List<com.drstrong.health.common.vo.recom.DiagnosisVO> selectDiagnosisVOList(String searchKey);

    DiagnosisRationalityResponse checkDiagnosisRationality(QueryDiagnosisRationalityReq req);

    Map<String, com.drstrong.health.common.vo.recom.DiagnosisVO> convertDiagnosisData(ConvertDiagnosisDataVO convertDiagnosisDataVO);
}