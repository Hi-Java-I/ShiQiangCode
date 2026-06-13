package com.naiterui.ehp.bs.recommend.controller.diagnosis;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryDiagnosisRationalityReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.DiagnosisRationalityResponse;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.sort.ABCUtil;
import com.naiterui.ehp.bs.recommend.controller.request.SearchDiagnosisRequest;
import com.naiterui.ehp.bs.recommend.service.IDrHistoryDiagnosisService;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.ActivityDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.CommonlyUseDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisHistoryVO;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IChineseDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.param.CommonDiagnosisVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import springfox.documentation.annotations.ApiIgnore;

import static com.naiterui.ehp.bs.recommend.bean.MedicationRecom.RECOM_TYPE_CHINESE;
import static com.naiterui.ehp.bs.recommend.bean.MedicationRecom.RECOM_TYPE_WESTERN;

/**
 * 诊断相关
 *
 * @author wangchuan
 * @Date 2017年7月22日
 * @since V2.9.0
 */
@Api(tags = "诊断相关")
@RequestMapping("diagnosis")
@RestController
public class DiagnosisController {
    private static final Logger LOGGER = LoggerFactory.getLogger(DiagnosisController.class);

    @Autowired
    private IDrDiagnosisService diagnosisService;
    @Autowired
    private IChineseDiagnosisService chineseDiagnosisService;

    @Autowired
    private IDrHistoryDiagnosisService historyDiagnosisService;


    /**
     * 医生发送处方的历史诊断列表 区分中西处方诊断
     * @param doctorId
     * @param medicationType
     * @return
     * @throws Exception
     */
    @GetMapping("/history/list")
    @ApiOperation(value = "获取医生历史诊断列表",httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "medicationType", value = "中西医标识: 1 西药处方 2 中药处方 -1 不区分", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<List<DiagnosisHistoryVO>> getDiagnosisHistoryList(Long doctorId, Integer medicationType) throws Exception {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        AssertUtils.notNull(medicationType, "诊断类型不能为空");
        LOGGER.info("------getDiagnosisHistoryList param, doctorId={}, medicationType={}, userId={}, role={}", doctorId, medicationType, userId, role);
        //除医生端外，其他端根据角色查询
        if (!AccountTypeEnum.DOCTOR.getValue().equals(role)){
            List<DiagnosisHistoryVO> vos = historyDiagnosisService.getDiagnosisHistoryListByRole(userId, medicationType, role);
            filterCustomDiagnosis(vos);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vos);
        }
        // 医生端开方搜索历史诊断
        AssertUtils.notNull(doctorId, "doctorId不能为空");
        List<DiagnosisHistoryVO> vos = historyDiagnosisService.getDiagnosisHistoryList(doctorId, medicationType);
        // 升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id
        historyDiagnosisService.replaceWesternDiagnosisId(vos);
        filterCustomDiagnosis(vos);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vos);
    }

    /**
     * 过滤掉自定义的诊断
     * @param vos
     */
    private void filterCustomDiagnosis(List<DiagnosisHistoryVO> vos) {
        if (CollectionUtil.isEmpty(vos)) {
            return;
        }
        // 过滤掉 diagnosisType = 3 的数据
        vos.removeIf(diagnosisHistoryVO -> diagnosisHistoryVO.getDiagnosisType().equals(3));
    }

    @GetMapping("/commonly/use/list")
    @ApiOperation(value = "获取常用诊断列表",httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "medicationType", value = "中西医标识: 1 西药处方 2 中药处方 -1 不区分", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<List<CommonlyUseDiagnosisVO>> getCommonlyUseDiagnosisList(@RequestParam("doctorId") Long doctorId, @RequestParam("medicationType") Integer medicationType) throws Exception {
        List<CommonlyUseDiagnosisVO> vos = historyDiagnosisService.getCommonlyUseDiagnosisList(doctorId, medicationType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vos);
    }

    @GetMapping("/history/list/BD")
    @ApiOperation(value = "【BD端】获取医生历史诊断列表",httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "medicationType", value = "中西医标识: 1 西药处方 2 中药处方 -1 不区分", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<List<DiagnosisHistoryVO>> getDiagnosisHistoryListForBd(@RequestParam("doctorId") Long doctorId, @RequestParam("medicationType") Integer medicationType,
                                                                             @RequestParam("roleId") Integer roleId, @RequestParam("ucDoctorId") Long ucDoctorId) throws Exception {
        AssertUtils.notNull(medicationType, "诊断类型不能为空");
        LOGGER.info("------getDiagnosisHistoryList param, doctorId={}, medicationType={}, userId={}, role={}", doctorId, medicationType, ucDoctorId, roleId);
        //除医生端外，其他端根据角色查询
        if (!AccountTypeEnum.DOCTOR.getValue().equals(roleId)){
            List<DiagnosisHistoryVO> vos = historyDiagnosisService.getDiagnosisHistoryListByRole(ucDoctorId, medicationType, roleId);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vos);
        }
        // 医生端开方搜索历史诊断
        AssertUtils.notNull(doctorId, "doctorId不能为空");
        List<DiagnosisHistoryVO> vos = historyDiagnosisService.getDiagnosisHistoryList(doctorId, medicationType);
        // 升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id
        historyDiagnosisService.replaceWesternDiagnosisId(vos);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vos);
    }

    /**
     * 清除历史诊断
     * @param doctorId
     * @param medicationType
     * @return
     * @throws Exception
     */
    @RequestMapping("/history/clear")
    @ApiOperation(value = "清空医生历史诊断",httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "medicationType", value = "中西医标识: 1 西药处方 2 中药处方 -1 不区分", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<Void> clearDiagnosisHistory(Long doctorId, Integer medicationType) throws Exception {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        AssertUtils.notNull(medicationType, "诊断类型不能为空");
        LOGGER.info("------clearDiagnosisHistory param, doctorId={}, medicationType={}, userId={}, role={}", doctorId, medicationType, userId, role);
        if (!AccountTypeEnum.DOCTOR.getValue().equals(role)){
            historyDiagnosisService.clearDiagnosisHistoryByRole(userId, medicationType, role);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        }
        AssertUtils.notNull(doctorId, "doctorId不能为空");
        historyDiagnosisService.clearDiagnosisHistory(doctorId, medicationType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @RequestMapping("/history/clear/BD")
    @ApiOperation(value = "【BD端】清空医生历史诊断",httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "medicationType", value = "中西医标识: 1 西药处方 2 中药处方 -1 不区分", required = true, dataType = "int", paramType = "query")})
    public ResponseVO<Void> clearDiagnosisHistoryForBd(@RequestParam("doctorId") Long doctorId, @RequestParam("medicationType") Integer medicationType,
                                                  @RequestParam("roleId") Integer roleId, @RequestParam("ucDoctorId") Long ucDoctorId) throws Exception {
        AssertUtils.notNull(medicationType, "诊断类型不能为空");
        LOGGER.info("------clearDiagnosisHistory param, doctorId={}, medicationType={}, userId={}, role={}", doctorId, medicationType, ucDoctorId, roleId);
        if (!AccountTypeEnum.DOCTOR.getValue().equals(roleId)){
            historyDiagnosisService.clearDiagnosisHistoryByRole(ucDoctorId, medicationType, roleId);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        }
        AssertUtils.notNull(doctorId, "doctorId不能为空");
        historyDiagnosisService.clearDiagnosisHistory(doctorId, medicationType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 诊断库abc列表
     *
     * @param doctorId
     *
     * @return
     *
     * @throws Exception
     * @since V3.5.0
     */

    @RequestMapping("new/list")
    @ApiOperation(value = "获取临床诊断列表",httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "chineseMedicine", value = "是否中医（1是 0否）", required = false, dataType = "int", paramType = "query")})
    public ResponseVO<CommonDiagnosisVO> getNewDiagnosisList(Long doctorId, Integer chineseMedicine) throws Exception {
        LOGGER.info("------medicationRecom getDiagnosisList param; doctorId={}", doctorId);
        if (doctorId == null) {
            LOGGER.info("获取临床诊断列表，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        CommonDiagnosisVO commonDiagnosisVO = this.diagnosisService.findCommonDiagnosis(doctorId, chineseMedicine);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, commonDiagnosisVO);
    }

    /**
     * 临床诊断搜索结果
     *
     * @param request
     * @param paramVO
     * @return
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年7月28日
     * @since V2.9.0
     */
    @RequestMapping("search")
    @ApiOperation(value = "中西医诊断搜索列表", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "keyword", value = "关键字", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "skuIds", value = "skuIds列表,逗号分隔", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "chineseMedicine", value = "是否中医（1是 0否）", required = false, dataType = "int", paramType = "query")})
    public ResponseVO<PageVO<DiagnosisVO>> searchDiagnosis(SearchDiagnosisRequest request, PageParamVO paramVO) throws BusinessException {
        Long doctorId = request.getDoctorId();
        String keyWord = request.getKeyword();
        String skuIds = request.getSkuIds();
        LOGGER.info("------medicationRecom searchDiagnosis param; doctorId={}, keyword={}, skuIds={}, paramVo {}", doctorId, keyWord, skuIds, paramVO);
//        if (doctorId == null) {
//            LOGGER.info("临床诊断搜索列表，医生ID为空");
//            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
//        }
        // 当关键为空时，返回空信息，不进行搜索
        if (!StringUtils.hasText(keyWord)) {
            return PublicService.returnResponseVO(new PageVO<>());
        }
        List<Long> skuIdList = new ArrayList<>();
        if (StringUtils.hasText(skuIds)) {
            skuIdList = StringUtil.convertLongStr2List(skuIds, ",");
        }
        PageVO<DiagnosisVO> page = null;
        if (request.getChineseMedicine() == null || request.getChineseMedicine() != 1) {
            page = diagnosisService.searchDiagnosisList(doctorId, keyWord, skuIdList, paramVO);
        } else {
            page = chineseDiagnosisService.searchDiagnosisList(doctorId, keyWord, skuIdList, paramVO);
        }
        List<DiagnosisVO> diagnosisVOList = page.getResult();
        if (CollectionUtils.isNotEmpty(diagnosisVOList)) {
            for (DiagnosisVO diagnosisVO : diagnosisVOList) {
                String mainCode = diagnosisVO.getMainCode() == null ? "" : diagnosisVO.getMainCode();
                String attachCode = diagnosisVO.getAttachCode() == null ? "" : diagnosisVO.getAttachCode();
                diagnosisVO.setCode(mainCode + attachCode);
                diagnosisVO.setDiagnosisType(diagnosisVO.getType() == 0? Integer.valueOf(RECOM_TYPE_WESTERN) :diagnosisVO.getType()==1?RECOM_TYPE_CHINESE:null);
            }
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, page);
    }


    @RequestMapping("search/new")
    @ApiOperation(value = "中西医诊断搜索列表（支持合并搜索）",httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "keyword", value = "关键字", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "skuIds", value = "skuIds列表,逗号分隔", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "chineseMedicine", value = "是否中医（1是 0否 -1合并搜索）", required = false, dataType = "int", paramType = "query") })
    public ResponseVO<PageVO<DiagnosisVO>> searchDiagnosisNew(Long doctorId, String keyword, PageParamVO paramVO, String skuIds, Integer chineseMedicine) throws BusinessException {
        LOGGER.info("------medicationRecom searchDiagnosis param; doctorId={}, keyword={}, skuIds={}, paramVo {}", doctorId, keyword, skuIds, paramVO);

        //经排查doctorId并未用到，屏蔽校验
//        if (doctorId == null) {
//            LOGGER.info("临床诊断搜索列表，医生ID为空");
//            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
//        }
        // 当关键为空时，返回空信息，不进行搜索
        if (!StringUtils.hasText(keyword)) {
            return PublicService.returnResponseVO(new PageVO<>());
        }
        List<Long> skuIdList = new ArrayList<>();
        if (StringUtils.hasText(skuIds)) {
            skuIdList = StringUtil.convertLongStr2List(skuIds, ",");
        }
        PageVO<DiagnosisVO> page = null;
        if (chineseMedicine == -1) {
            PageVO<DiagnosisVO> westPage = diagnosisService.searchDiagnosisList(doctorId, keyword, skuIdList, paramVO);
            PageVO<DiagnosisVO> chinesePage = chineseDiagnosisService.searchDiagnosisList(doctorId, keyword, skuIdList, paramVO);
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            diagnosisVOList.addAll(westPage.getResult());
            diagnosisVOList.addAll(chinesePage.getResult());

            //诊断按搜索权重排序
            diagnosisVOList = CollUtil.sort(diagnosisVOList, (x, y) -> y.getScore().compareTo(x.getScore()));

            int westPageTotalCount = westPage.getTotalCount();
            int chinesePageTotalCount = chinesePage.getTotalCount();
            int totalCount = westPageTotalCount + chinesePageTotalCount;

            page = PageVO.newBuilder().pageNo(paramVO.getPage()).pageSize(paramVO.getNum()).totalCount(totalCount).result(diagnosisVOList).build();
        }else if (chineseMedicine == null || chineseMedicine != 1) {
            page = diagnosisService.searchDiagnosisList(doctorId, keyword, skuIdList, paramVO);
        } else{
            page = chineseDiagnosisService.searchDiagnosisList(doctorId, keyword, skuIdList, paramVO);
        }
        List<DiagnosisVO> diagnosisVOList = page.getResult();
        if (CollectionUtils.isNotEmpty(diagnosisVOList)) {
            for (DiagnosisVO diagnosisVO : diagnosisVOList) {
                String mainCode = diagnosisVO.getMainCode() == null ? "" : diagnosisVO.getMainCode();
                String attachCode = diagnosisVO.getAttachCode() == null ? "" : diagnosisVO.getAttachCode();
                diagnosisVO.setCode(mainCode + attachCode);
            }
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, page);
    }

    /**
     * 标准诊断库导入
     *
     * @param sign
     * @see DiagnosisManageController#importWesternDiagnosis(java.lang.Integer, org.springframework.web.multipart.MultipartFile)
     * @return
     */
    @Deprecated
    @RequestMapping("import")
    @ApiIgnore
    public ResponseVO<Void> importStandard(String sign, @RequestParam("file") MultipartFile file) throws Exception {
        LOGGER.info("improt standard diagnosis ,file names {} ", file.getOriginalFilename());
        if (!"12345678qwertpou".equals(sign)) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR);
        }
        this.diagnosisService.saveImportFile(file);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 标准库索引创建(批量导入时候调用)
     */
    @RequestMapping("createStandardIndexData")
    public ResponseVO<Long> createStandardIndexData() throws IOException {
        long start = System.currentTimeMillis();
        LOGGER.info("findStandardIndexData start.");
        long count = this.diagnosisService.createStardandDiagnosisIndex();

        LOGGER.info("findStandardIndexData end. cost:" + (System.currentTimeMillis() - start));
        return PublicService.returnResponseVO(count);
    }

    /**
     * 临观诊断列表接口（按照字母排序）
     */
    @RequestMapping("getAllActivityDiagnosisList")
    @ApiOperation(value = "临观诊断列表接口（按照字母排序）",httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "historyFlag", value = "是否历史活动", dataType = "Boolean", paramType = "query")})
    public ResponseVO<List<ABCUtil.ABCVO<ActivityDiagnosisVO>>> getAllActivityDiagnosisList(Long doctorId, Boolean historyFlag) throws Exception {
        List<ABCUtil.ABCVO<ActivityDiagnosisVO>> list = this.diagnosisService.getAllActivityDiagnosisList(doctorId, historyFlag);
        return PublicService.returnResponseVO(list);
    }

    /**
     * 临观诊断搜索接口
     */
    @RequestMapping("searchActivityDiagnosis")
    @ApiOperation(value = "临观诊断搜索接口",httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "diagnosisName", value = "诊断名称", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "historyFlag", value = "是否历史活动", dataType = "Boolean", paramType = "query")})
    public ResponseVO<List<ActivityDiagnosisVO>> searchActivityDiagnosis(Long doctorId, String diagnosisName, Boolean historyFlag) {
        List<ActivityDiagnosisVO> list = this.diagnosisService.searchActivityDiagnosis(doctorId, diagnosisName, historyFlag);
        return PublicService.returnResponseVO(list);
    }

    @PostMapping("/checkDiagnosisRationality")
    public Result<DiagnosisRationalityResponse> checkDiagnosisRationality(@RequestBody QueryDiagnosisRationalityReq req) {
        return Result.success(diagnosisService.checkDiagnosisRationality(req));
    }

}
