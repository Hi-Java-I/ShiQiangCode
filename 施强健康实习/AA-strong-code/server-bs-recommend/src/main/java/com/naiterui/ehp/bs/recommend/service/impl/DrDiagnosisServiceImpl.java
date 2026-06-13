package com.naiterui.ehp.bs.recommend.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.QueryDiagnosisRationalityReq;
import com.drstrong.health.common.vo.ConvertDiagnosisDataVO;
import com.drstrong.health.common.vo.DiagnosisRationalityResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.recommend.PatientInfoAndDiagnosisBO;
import com.naiterui.ehp.bp.constants.ActivityTemplateConstant;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bs.recommend.enums.DiagnosisEnum;
import com.naiterui.ehp.bs.recommend.mapper.*;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.service.IChineseDiagnosisService;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.sort.ABCUtil;
import com.naiterui.ehp.bp.utils.sort.ABCUtil.ABCVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.remote.IRemoter;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.vo.param.CommonDiagnosisVO;

import javax.annotation.Resource;

@Service
public class DrDiagnosisServiceImpl extends BaseIndexService implements IDrDiagnosisService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrDiagnosisServiceImpl.class);
    // 默认读取数据页码
    private static final int PAGE = 1;
    // 默认读取数据每页条数
    private static final int NUM = Page.MAX_PAGESIZE;

    // 诊断索引的名称
    public static final String INDEX_NAME = "diagnosis";

    public static final String DATA_VERSION = "dataVersion";
    // 单处方逻辑最大药品数，为保证性能如果skuId大于10则只取前10(正常单张处方药品数应不大于5)
    private static final Integer DIAGNOSIS_MAX_SKU = 10;
    // 单诊断基础分值
    private static final float DIAGNOSIS_SINGLE_POINT = 1.50f;
    // 单诊断最大分值
    private static final float DIAGNOSIS_SINGLE_POINT_MAX = 4.50f;

    @Autowired
    private IDrStandardDiagnosisDao standardDiagnosisDao;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;
    @Autowired
    private MedicationRecomMapper medicationRecomMapper;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private PrescriptionRecomDiagnosisMapper prescriptionRecomDiagnosisMapper;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private IChineseDiagnosisService chineseDiagnosisService;

    @Resource
    private DrStandardDiagnosisMapper drStandardDiagnosisMapper;

    @Resource
    private ChineseDiagnosisMapper chineseDiagnosisMapper;

    public static final Integer TOP_100 = 100;


    private static String RECOM_DELETE_DIAGNOSE_TIP = ConfigUtil.getString("recom.delete.diagnose.tip");


    /**
     * 查询指定id列表的标准诊断
     *
     * @param idSet
     *
     * @return
     */
    @Override
    public List<DrStandardDiagnosis> findStandardByIds(Set<Long> idSet) {
        return this.standardDiagnosisDao.findByIds(idSet);
    }

    /**
     * 解析excel文件
     *
     * @param wb
     *
     * @return
     */

    private List<DrStandardDiagnosis> parseWorkbook(Workbook wb) {
        Sheet sheet = wb.getSheetAt(0);
        // 获取文件的总行数(长度)
        int rowLength = sheet.getLastRowNum();

        List<DrStandardDiagnosis> list = new ArrayList<>(10000);
        // 迭代文件，读取文件内容
        for (int rowNum = 2; rowNum <= rowLength; rowNum++) {
            Row row = sheet.getRow(rowNum);
            Cell mainCodeCell = row.getCell(0);
            Cell attchCodeCell = row.getCell(1);
            Cell nameCell = row.getCell(2);
            Cell aliasCell = row.getCell(3);
            String mainCode = mainCodeCell == null ? "" : mainCodeCell.getStringCellValue().trim();
            String attchCode = attchCodeCell == null ? "" : attchCodeCell.getStringCellValue().trim();
            String name = nameCell == null ? "" : nameCell.getStringCellValue().trim();
            String alias = aliasCell == null ? "" : aliasCell.getStringCellValue().trim();
            list.add(new DrStandardDiagnosis(mainCode, attchCode, name, alias));
        }
        return list;
    }

    /**
     * 保存医生自定义诊断(推荐用药时候)
     * DrDiagnosisServiceImpl.saveCommmonDiagnosis()
     *
     * @param doctorId
     * @param nameList
     *
     * @return
     *
     * @throws BusinessException
     * @Author chenlin
     * @Date 2017年8月16日
     * @since 1.0.0
     */

    private List<DiagnosisVO> saveCustomDiagnosis(Long doctorId, List<String> nameList) throws BusinessException {

        List<DiagnosisVO> customList = new ArrayList<>();
        for (String tempName : nameList) {
            if (StringUtils.isEmpty(tempName)) {
                LOGGER.error("save custom diagnosis doctorId {} and name {} is empty ", doctorId, tempName);
                continue;
            }
            String name = tempName.trim();
            if (name.length() > 40) {
                LOGGER.error("save custom diagnosis doctorId {} and name {} is more length ", doctorId, name);
                throw new BusinessException(ExceptionCodes.INPUT_TOO_LONG);
            }
            // 查询诊断名称是否存在于标准诊断中，如果存在直接返回标准库id即可
            long id = this.standardDiagnosisDao.findIdByName(name);
            if (id > 0) {
                LOGGER.info("save custom diagnosis doctorId {} and name {} is standrad already exists ", doctorId, name);
                DiagnosisVO diagnosis = new DiagnosisVO(id, name, DiagnosisVO.TYPE_STANDARD);
                customList.add(diagnosis);
                continue;
            }
        }
        return customList;
    }

    @Override
    public void saveImportFile(MultipartFile file) throws Exception {
        if (file == null) {
            LOGGER.error("file is null");
            return;
        }

        // 读取文件到workbook,并关闭文件流
        LOGGER.info("start read file ...");
        InputStream is = file.getInputStream();
        Workbook wb = WorkbookFactory.create(is);
        is.close();

        // 解析workbook内容为实体
        LOGGER.info("parse file to list ...");
        List<DrStandardDiagnosis> list = this.parseWorkbook(wb);

        // 保存标准诊断
        LOGGER.info("start save list to db ...");
        this.saveStandardDiagnosis(list);
        LOGGER.info("end save list to db ...");

    }

    private void saveStandardDiagnosis(List<DrStandardDiagnosis> list) {

        // 判断集合是否为空
        if (list == null || list.isEmpty()) {
            LOGGER.error("parse file to list is empty");
            return;
        }

        for (DrStandardDiagnosis diagnosis : list) {
            String name = diagnosis.getName();
            // 如果名称为空，则跳过该条记录
            if (StringUtils.isEmpty(name)) {
                LOGGER.error("inline the diagnosis name is empty");
                continue;
            }

            // 判断名称是在标准库中已经存在
            long id = this.standardDiagnosisDao.findIdByName(name);
            if (id > 0) {
                LOGGER.error("inline the diagnosis name {} is already exsits", name);
                continue;
            }

            // 保存到标准库
            this.standardDiagnosisDao.save(diagnosis);
        }

    }


    @Override
    public List<DiagnosisVO> updateCommonDiagnosis(Long doctorId, List<String> diagnosisList) throws BusinessException {

        if (CollUtil.isEmpty(diagnosisList)) {
            return Collections.emptyList();
        }

        // 1 从标准诊断中查询
        Set<Long> standardIds = new HashSet<>();
        List<DiagnosisVO> resultList = new ArrayList<>();
        List<DrStandardDiagnosis> standardList = this.standardDiagnosisDao.findByNames(diagnosisList);
        for (DrStandardDiagnosis diagnosis : standardList) {
            String name = diagnosis.getName();
            if (diagnosisList.remove(name)) {
                DiagnosisVO vo = new DiagnosisVO(diagnosis.getId(), diagnosis.getName(), DiagnosisVO.TYPE_STANDARD);
                resultList.add(vo);
                standardIds.add(diagnosis.getId());
            }
        }

        if (CollectionUtils.isNotEmpty(diagnosisList)) {
            //如果是灰度诊断医生,则过滤掉非标准诊断
            RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null, true);
            if (null == userInfo || null == userInfo.getDoctor()) {
                LOGGER.warn("[更新诊断] updateCommonDiagnosis error ; 用户信息异常 : doctorId={}", doctorId);
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
            }
            RecomDoctorBO doctorBO = userInfo.getDoctor();
            if (doctorBO.getLabel() != null && doctorBO.getLabel().getDiagnosis()) {
                diagnosisList.clear();
            }
        }

        // 3.保存剩余的诊断为自定义诊断
        List<DiagnosisVO> list = this.saveCustomDiagnosis(doctorId, diagnosisList);
        resultList.addAll(list);
        for (DiagnosisVO vo : list) {
            Long id = vo.getId();
            if (vo.getType() == DiagnosisVO.TYPE_STANDARD) {
                standardIds.add(id);
            }
        }

        // 4.计算出自定义+标准的诊断，将其标识为id+type的字符串
        Set<String> diagnosisRedisValue = new HashSet<>();
        this.addDiagnosisRedisKey(diagnosisRedisValue, DiagnosisVO.TYPE_STANDARD, standardIds);

        // 5 更新redis中常用诊断数据
        Map<String, Double> diagnosisScoreMap = new HashMap<>();
        double now = (double) System.currentTimeMillis();
        for (String idType : diagnosisRedisValue) {
            diagnosisScoreMap.put(idType, now);
        }
        if (!diagnosisScoreMap.isEmpty()) {
            String key = this.getTopDiagnosisKey(doctorId);
            RedisUtil.zsetOps().zadd(this.getTopDiagnosisKey(doctorId), diagnosisScoreMap);
            Long mapSize = RedisUtil.zsetOps().zcard(key);
            //超过100个的值删除
            //修改原有逻辑bug
            if (mapSize > TOP_100) {
                Long stop = mapSize - 100;
                //按照排名范围删除元素，按照分数从小到大的顺序删除所指定的排名范围内的所有元素
                RedisUtil.zsetOps().zremrangeByRank(key, 0, stop - 1);
            }
        }

        return resultList;
    }

    private void addDiagnosisRedisKey(Set<String> diagnosisRedisValue, int type, Set<Long> diagnosisId) {
        for (Long id : diagnosisId) {
            diagnosisRedisValue.add(id + "-" + type);
        }
    }


    private String getTopDiagnosisKey(Long doctorId) {
        return CommonConstant.REDIS_PRE_DR + "top_diagnosis_" + doctorId;
    }

    private String getTopChineseDiagnosisKey(Long doctorId) {
        return CommonConstant.REDIS_PRE_DR + "top_chinese_diagnosis_" + doctorId;
    }

    /**
     * 找到常用诊断列表
     * DrDiagnosisServiceImpl.findCommonDiagnosis()
     *
     * @param doctorId
     *
     * @throws IllegalAccessException
     * @throws IllegalArgumentException
     * @throws NoSuchFieldException
     * @throws SecurityException
     * @Author chenlin
     * @Date 2017年7月31日
     * @since 1.0.0
     */

    @Override
    @Transactional
    public CommonDiagnosisVO findCommonDiagnosis(Long doctorId, Integer chineseMedicine) throws Exception {
        CommonDiagnosisVO commonDiagnosisVO = new CommonDiagnosisVO();
        commonDiagnosisVO.setStandard(CommonDiagnosisVO.STANDARD_NO);
        // 1 迭代处理诊断，帅选出自定义诊断
        String redisKey;
        if (chineseMedicine == null || chineseMedicine != 1) {
            redisKey = this.getTopDiagnosisKey(doctorId);
        }else{
            redisKey = this.getTopChineseDiagnosisKey(doctorId);
        }
        Set<String> disanosisSet = RedisUtil.zsetOps().zrevrange(redisKey, 0, 99);
        Set<Long> customDiag = new HashSet<>();
        Set<Long> standardDiag = new HashSet<>();
        Map<String, DiagnosisVO> map = new LinkedHashMap<>();
        for (String idType : disanosisSet) {
            String[] idTypeArr = idType.split("-");
            map.put(idType, null);
            if (idTypeArr.length == 2) {
                Long id = Long.parseLong(idTypeArr[0]);
                int type = Integer.parseInt(idTypeArr[1]);
                if (type == DiagnosisVO.TYPE_CUSTOM) {
                    customDiag.add(id);
                } else if (type == DiagnosisVO.TYPE_STANDARD) {
                    standardDiag.add(id);
                }
            }
        }
        //医生端3.5  灰度诊断医生删除非标准诊断  2018-11-20 王林
        Integer deleteShow = DiagnosisVO.DELETE_LINE_NO_SHOW;
        RecomUserInfoBO userInfo = null;
        //v2.18医生是否停用新增校验
        try {
            userInfo = this.remoter.getUserInfo(doctorId, null, true);
        } catch (BusinessException e) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ENABLE);
        }
        if (null == userInfo || null == userInfo.getDoctor()) {
            LOGGER.warn("[诊断列表] repeat error ; 用户信息异常 : doctorId={}", doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        RecomDoctorBO doctorBO = userInfo.getDoctor();
        //表示医生是灰度诊断医生,删除非标准诊断
        if (doctorBO.getLabel() != null && doctorBO.getLabel().getDiagnosis()) {
            deleteShow = DiagnosisVO.DELETE_LINE_SHOW;
            commonDiagnosisVO.setStandard(CommonDiagnosisVO.STANDARD_YES);
        }

        if (!standardDiag.isEmpty()) {
            if (chineseMedicine==null || chineseMedicine != 1) {
                List<DrStandardDiagnosis> standardDiagList = this.standardDiagnosisDao.findByIds(standardDiag);
                if (!standardDiagList.isEmpty()) {
                    for (DrStandardDiagnosis diagnosis : standardDiagList) {
                        DiagnosisVO vo = new DiagnosisVO();
                        Long id = diagnosis.getId();
                        vo.setId(id);
                        vo.setName(diagnosis.getName());
                        vo.setType(DiagnosisVO.TYPE_STANDARD);
                        vo.setDeleteLineShow(DiagnosisVO.DELETE_LINE_NO_SHOW);
                        map.put(id + "-" + DiagnosisVO.TYPE_STANDARD, vo);
                    }
                }
            }else {
                List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(standardDiag);
                if (!chineseDiagnoses.isEmpty()) {
                    for (ChineseDiagnosis diagnosis : chineseDiagnoses) {
                        DiagnosisVO vo = new DiagnosisVO();
                        Long id = diagnosis.getId();
                        vo.setId(id);
                        vo.setName(diagnosis.getName());
                        vo.setType(DiagnosisVO.TYPE_STANDARD);
                        vo.setDeleteLineShow(DiagnosisVO.DELETE_LINE_NO_SHOW);
                        map.put(id + "-" + DiagnosisVO.TYPE_STANDARD, vo);
                    }
                }
            }
        }

        List<DiagnosisVO> list = new ArrayList<>(100);
        for (Entry<String, DiagnosisVO> entry : map.entrySet()) {
            String key = entry.getKey();
            DiagnosisVO value = map.get(key);
            if (value != null) {
                list.add(value);
            }
        }
        List<ABCVO<DiagnosisVO>> diagnosisList = ABCUtil.toABC(list, "name", DiagnosisVO.class);
        commonDiagnosisVO.setList(diagnosisList);
        return commonDiagnosisVO;
    }

    /**
     * 获取标准诊断
     *
     * @param list
     *
     * @return
     *
     * @throws BusinessException
     */

    @Override
    public RecomDiagnosisBO getStandardDiagnosis(List<String> list) throws BusinessException {
        RecomDiagnosisBO recomDiagnosisBO = new RecomDiagnosisBO();
        List<DrStandardDiagnosis> drStandardDiagnoses = standardDiagnosisDao.findByNames(list);
        List<String> diagnosisList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(drStandardDiagnoses)) {
            if (drStandardDiagnoses.size() != list.size()) {
                recomDiagnosisBO.setDiagnoseDeleteTip(RECOM_DELETE_DIAGNOSE_TIP);
            }
            for (DrStandardDiagnosis tempDiagnosis : drStandardDiagnoses) {
                diagnosisList.add(tempDiagnosis.getName());
            }
        } else {
            recomDiagnosisBO.setDiagnoseDeleteTip(RECOM_DELETE_DIAGNOSE_TIP);
        }
        recomDiagnosisBO.setDiagnosis(diagnosisList);
        return recomDiagnosisBO;
    }

    @Override
    public List<DiagnosisBO> getDiagnosisByNames(List<String> diagnosis){
        List<DiagnosisBO> boList = new ArrayList<>();
        List<DrStandardDiagnosis> drStandardDiagnoses = standardDiagnosisDao.findByNames(diagnosis);
        if (CollectionUtils.isEmpty(drStandardDiagnoses)){
            return boList;
        }
        drStandardDiagnoses.forEach(drStandardDiagnosis -> {
            DiagnosisBO bo = new DiagnosisBO();
            bo.setId(drStandardDiagnosis.getId());
            bo.setName(drStandardDiagnosis.getName());
            boList.add(bo);
        });
        return boList;
    }

    @Override
    public List<DiagnosisBO> findByRecommendId(Long recommendId) {
        List<DiagnosisBO> boList = new ArrayList<>();
        List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnoses = medicationRecomDiagnosisDao
                .getRecomDiagnosisByRecomId(recommendId);
        if (CollectionUtils.isEmpty(drMedicationRecomDiagnoses)){
            return boList;
        }
        for (DrMedicationRecomDiagnosis diagnosis : drMedicationRecomDiagnoses) {
            DiagnosisBO bo = new DiagnosisBO();
            bo.setId(diagnosis.getDiagnosisId());
            bo.setName(diagnosis.getName());
            boList.add(bo);
        }
        return boList;
    }

    @Override
    public List<DiagnosisBO> getDiagnosisByNamesChinese(List<String> diagnosis) {
        List<DiagnosisBO> boList = new ArrayList<>();
        List<ChineseDiagnosis> drStandardDiagnoses = chineseDiagnosisDao.findByNames(diagnosis);
        if (CollectionUtils.isEmpty(drStandardDiagnoses)){
            return boList;
        }
        drStandardDiagnoses.forEach(drStandardDiagnosis -> {
            DiagnosisBO bo = new DiagnosisBO();
            bo.setId(drStandardDiagnosis.getId());
            bo.setName(drStandardDiagnosis.getName());
            boList.add(bo);
        });
        return boList;
    }

    @Override
    public List<DiagnosisBO> findLastDiagnosisList(Long doctorId, Long patientId, Integer ifChinese) {
        List<DiagnosisBO> diagnosisBOList = new ArrayList<>();
        Integer recomType = MedicationRecom.RECOM_TYPE_WESTERN;
        if (ifChinese==1){
            recomType = MedicationRecom.RECOM_TYPE_CHINESE;
        }
        MedicationRecom medicationRecom = medicationRecomMapper.getLastMedicationRecomId(recomType, doctorId, patientId);
        if (medicationRecom == null){
            return diagnosisBOList;
        }
        List<DrMedicationRecomDiagnosis> recomDiagnoses= medicationRecomDiagnosisDao.getRecomDiagnosisByRecomIdAsc(medicationRecom.getId());
        for (DrMedicationRecomDiagnosis recomDiagnosis : recomDiagnoses) {
            DiagnosisBO bo = new DiagnosisBO();
            bo.setId(recomDiagnosis.getDiagnosisId());
            bo.setName(recomDiagnosis.getName());
            diagnosisBOList.add(bo);
        }
        return diagnosisBOList;
    }


    @Override
    public List<DiagnosisBO> findLastDiagnosisListPatientMerge(Long doctorId, Long ucPatientId, Integer ifChinese, Long patientProfileId) {
        List<DiagnosisBO> diagnosisBOList = new ArrayList<>();
        Integer recomType = MedicationRecom.RECOM_TYPE_WESTERN;
        if (ifChinese==1){
            recomType = MedicationRecom.RECOM_TYPE_CHINESE;
        }
        MedicationRecom medicationRecom = medicationRecomMapper.getLastMedicationRecomIdPatientMerge(recomType, doctorId, ucPatientId, patientProfileId);
        if (medicationRecom == null){
            return diagnosisBOList;
        }
        List<DrMedicationRecomDiagnosis> recomDiagnoses= medicationRecomDiagnosisDao.getRecomDiagnosisByRecomIdAsc(medicationRecom.getId());
        for (DrMedicationRecomDiagnosis recomDiagnosis : recomDiagnoses) {
            DiagnosisBO bo = new DiagnosisBO();
            bo.setId(recomDiagnosis.getDiagnosisId());
            bo.setName(recomDiagnosis.getName());
            bo.setRemark(recomDiagnosis.getRemark());
            diagnosisBOList.add(bo);
        }
        return diagnosisBOList;
    }

    @Override
    public long createStardandDiagnosisIndex() throws IOException {
        // 判断索引是否存在，如果不存在则创建索引
    	createIndexIfNecessary(INDEX_NAME);

        // 分页查询标准库数据，并创建记录
        int count = 0;
        Page<DrStandardDiagnosis> standardVO = standardDiagnosisDao.findOldDataByPage(PAGE, NUM);
        for (int i = PAGE; i <= standardVO.getTotalPages(); i++) {
            // 创建索引记录
            createOrUpdateStandardIndex(standardVO.getResult());
            LOGGER.info("分页创建标准诊断库索引P1:" + i + "/" + standardVO.getTotalPages());
            count += standardVO.getResult().size();
            if (i < standardVO.getTotalPages()) {
                standardVO = standardDiagnosisDao.findOldDataByPage(i + 1, NUM);
            }
        }
        return count;
    }
    
    private void createOrUpdateStandardIndex(final List<DrStandardDiagnosis> standardVO) throws IOException {
        if (CollectionUtils.isEmpty(standardVO)) {
            LOGGER.info("标准诊断数据结果集为空");
            return;
        }

        BulkRequest bulkRequest = new BulkRequest(INDEX_NAME);
        // 逐条组装记录
        standardVO.forEach(diagnosis -> {
            try {
                DiagnosisIndexVO vo = new DiagnosisIndexVO(diagnosis.getId(), diagnosis.getName(), diagnosis.getAlias(),
                        diagnosis.getCommonKeywords(), diagnosis.getMainCode(), diagnosis.getAttachCode(),
                        diagnosis.getWeightDef(), diagnosis.getWeightCustom(), diagnosis.getDataVersion());

                IndexRequest request = new IndexRequest(INDEX_NAME)
                		.id(String.valueOf(diagnosis.getId()))
                		.source(JacksonMapper.toJson(vo), XContentType.JSON);
                bulkRequest.add(request);
            } catch (JsonProcessingException e) {
                LOGGER.error(e.getMessage(), e);
            }
        });
        BulkResponse bulkResponse = esClient.bulk(bulkRequest, RequestOptions.DEFAULT);
        LOGGER.info("标准索引创建结果：" + bulkResponse.buildFailureMessage());
        if (bulkResponse.hasFailures()) {
            LOGGER.error("标准诊断索引插入数据失败！");
        }
    }

    @Override
    public PageVO<DiagnosisVO> searchDiagnosisList(Long doctorId, String key, List<Long> skuIds, PageParamVO paramVo) {

        String searchFiled = getSearchFiled(key);
        // ICD10西医诊断编码升级，查询es时，需要添加 data_version = 1 的条件，查询最新的ICD-10的诊断
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.matchQuery(searchFiled, key))
                .must(QueryBuilders.matchQuery(DATA_VERSION, DiagnosisEnum.WESTERN_DIAGNOSIS_ICD10.getDataVersion()));
//        MatchQueryBuilder builder = QueryBuilders.matchQuery(searchFiled,key);
        SearchRequest request = new SearchRequest(INDEX_NAME);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQueryBuilder);
        int start = (paramVo.getPage() - 1) * paramVo.getNum();
        sourceBuilder.from(start);
        sourceBuilder.size(paramVo.getNum());
        sourceBuilder.sort(SortBuilders.scoreSort());
        sourceBuilder.timeout(new TimeValue(60, TimeUnit.SECONDS));

        request.source(sourceBuilder);
        LOGGER.debug("search query: {}", sourceBuilder.toString());
        // 获取返回值，并进行处理
        SearchResponse response;
		try {
			response = esClient.search(request, RequestOptions.DEFAULT);
		} catch (IOException e) {
			throw new RuntimeException(e.getMessage(), e);
		}
        LOGGER.debug("search response: {}", response.toString());
        SearchHits shs = response.getHits();
        List<DiagnosisVO> list = new ArrayList<>();
        for (SearchHit hit : shs) {
            DiagnosisVO vo = new DiagnosisVO();
            vo.setId(new Long((Integer) (hit.getSourceAsMap().get("id"))));
            vo.setName((String) hit.getSourceAsMap().get("name"));
            vo.setAlias((String) hit.getSourceAsMap().get("alias"));
            vo.setType(Integer.parseInt(hit.getSourceAsMap().get("idType").toString().split("-")[1]));
            String mainCode = (String) hit.getSourceAsMap().get("mainCode");
            String attachCode = (String) hit.getSourceAsMap().get("attachCode");
            vo.setMainCode(mainCode == null ? "" : mainCode);
            vo.setAttachCode(attachCode == null ? "" : attachCode);
            vo.setScore(hit.getScore());
            Integer weightCustom = (Integer) hit.getSourceAsMap().get("weightCustom");
            vo.setWeightCustom(weightCustom);
            Integer weightDef = (Integer) hit.getSourceAsMap().get("weightDef");
            vo.setWeightDef(weightDef);
            vo.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
            list.add(vo);
        }
        // 拼装分页返回值
        return PageVO.newBuilder().pageNo(paramVo.getPage()).pageSize(paramVo.getNum()).totalCount((int) shs.getTotalHits().value).result(list).build();
    }

    private String getSearchFiled(String keyword){
        if (StringUtils.isEmpty(keyword)) {
            throw new IllegalArgumentException("搜索西药诊断关键字不能为空");
        }
        // 关键字匹配（中文字符）
        Pattern chinesePattern = Pattern.compile("[\\u4e00-\\u9fa5]+");
        Matcher match = chinesePattern.matcher(keyword);
        if (match.find() && match.group(0).equals(keyword)) {
            if (keyword.length() == 1) {
                // 只有一个中文，使用默认分词器查询
                return "name";
            }
            // 多个中文，使用ik分词器
            return "name.primitive";
        }

        // 使用拼音查询
        return "name.name";
    }
    /**
     * 计算药品适应症关键词出现次数
     *
     * @param skuIds
     * @return K:适应症, V:出现次数
     */
    private Map<String, Integer> countSkuIdDiagnosis(List<Long> skuIds) {

        Map<String, Integer> skuKeywordCountMap = new HashMap<>();

        int maxSku = skuIds.size() > DIAGNOSIS_MAX_SKU ? DIAGNOSIS_MAX_SKU : skuIds.size();
        for (int i = 0; i < maxSku; i++) {
            Long skuId = skuIds.get(i);
            Set<String> medicIndicationKeywordSet = RedisUtil.hashOps().hgetObject(PropertyValueConstants.REDIS_MEDIC_DIAGNOSIS_KEY, skuId + "");
            if (medicIndicationKeywordSet == null) {
                continue;
            }
            medicIndicationKeywordSet.forEach(k -> {
                if (skuKeywordCountMap.containsKey(k)) {
                    int count = skuKeywordCountMap.get(k) + 1;
                    skuKeywordCountMap.put(k, count);
                } else {
                    skuKeywordCountMap.put(k, 1);
                }
            });
        }
        return skuKeywordCountMap;
    }

    private Set<String> findCommonDiagnosis(Long doctorId) {
        // 1 迭代处理诊断，帅选出自定义诊断
        try {
            String redisKey = this.getTopDiagnosisKey(doctorId);
            return RedisUtil.zsetOps().zrevrange(redisKey, 0, 99);
        } catch (Exception e) {
            LOGGER.error("获取redis自定义诊断异常 doctorId:{}", doctorId, e);
            return Sets.newHashSet();
        }
    }
    
    @Override
    public Integer sync(List<ThirdDiagnosisSyncVO> vo) {
        // 查询标准诊断
        boolean hasCache = RedisUtil.keyOps().existsKey(PropertyValueConstants.REDIS_DIAGNOSIS_STANDARD_KEY);
        if (!hasCache) {
            // 缓存失效查询数据库
            List<String> standardNames = standardDiagnosisDao.getAllNames();
            String[] arr = standardNames.toArray(new String[standardNames.size()]);
            RedisUtil.setOps().sadd(PropertyValueConstants.REDIS_DIAGNOSIS_STANDARD_KEY, arr);
            // 该KEY使用频率为每天晚上固定时间点循环调用，总量约18000每1000条一次，因此设置缓存30分钟
            RedisUtil.keyOps().expire(PropertyValueConstants.REDIS_DIAGNOSIS_STANDARD_KEY, 1800);
            LOGGER.info("刷新标准诊断缓存 size:{}", standardNames.size());
        }

        // 从缓存中获取标准诊断列表
        Set<String> diagnosisStandardSet = RedisUtil.setOps().smembers(PropertyValueConstants.REDIS_DIAGNOSIS_STANDARD_KEY);
        Set<String> emptySku = new HashSet<>();
        // 有效sku
        int effectiveSku = 0;
        // 遍历药品关键字缓存交集后的记录
        for (ThirdDiagnosisSyncVO sku : vo) {
            if (sku.getIndicationKeywords() == null && sku.getDisease() == null) {
                continue;
            }
            // 替换中文逗号
            String keywords = sku.getIndicationKeywords() == null ? "" : sku.getIndicationKeywords().replaceAll("，", ",");
            String disease = sku.getDisease() == null ? "" : sku.getDisease().replaceAll("，", ",");
            String[] keywordsArr = (keywords + "," + disease).split(",");
            Set<String> keywordSet = new HashSet<>();
            for (String k : keywordsArr) {
                keywordSet.add(k);
            }
            keywordSet.retainAll(diagnosisStandardSet);
            if (keywordSet.isEmpty()) {
                emptySku.add(sku.getSkuId() + "");
            } else {
                RedisUtil.hashOps().hsetObject(PropertyValueConstants.REDIS_MEDIC_DIAGNOSIS_KEY, sku.getSkuId() + "", keywordSet);
                effectiveSku++;
            }

        }
        // 删除空记录的药品key
        if (emptySku.size() > 0) {
            Long delCount = RedisUtil.hashOps()
                                     .hdelObject(PropertyValueConstants.REDIS_MEDIC_DIAGNOSIS_KEY, emptySku.toArray(new String[emptySku.size()]));
            LOGGER.info("传入sku数量:{}, 删除无效sku:{}, 实际删除:{}", vo.size(), emptySku.size(), delCount);
        }
        return effectiveSku;
    }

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
    @Override
    public PatientInfoAndDiagnosisBO findLastDiagnosisListAndPatientInfoV2(Long doctorId, Long ucPatientId, Integer ifChinese, Integer businessType, Long patientProfileId) {
        int recomType = Objects.equals(ifChinese, 1) ? MedicationRecom.RECOM_TYPE_CHINESE : MedicationRecom.RECOM_TYPE_WESTERN;
        // 1、获取处方id
        MedicationRecom medicationRecom = null;
        if (ObjectUtil.isNotNull(businessType) && ObjectUtil.equals(businessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            recomType = MedicationRecom.RECOM_TYPE_CHINESE;
            //上次协定方实例
            medicationRecom = medicationRecomMapper.getLastXdfMedicationRecom(doctorId, ucPatientId, patientProfileId);
        } else {
            medicationRecom = medicationRecomMapper.getLastMedicationRecomIdPatientMerge(recomType, doctorId, ucPatientId, patientProfileId);
        }
        if (ObjectUtil.isNull(medicationRecom)) {
            LOGGER.info("没有找到处方信息，参数为：{},{},{}", recomType, doctorId, ucPatientId);
            return null;
        }
        Long recommendId = medicationRecom.getId();
        // 2、根据处方id，查询处方诊断信息
        List<DrMedicationRecomDiagnosis> recomDiagnoses = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomIdAsc(recommendId);
        // 3、获取处方中的患者个人信息
        DrMedicationRecomInfo medicationRecomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recommendId);
        // 4、组装信息返回
        PatientInfoAndDiagnosisBO infoAndDiagnosisBO = new PatientInfoAndDiagnosisBO();
        if (Objects.nonNull(medicationRecomInfo)) {
            infoAndDiagnosisBO.setPatientId(medicationRecomInfo.getPatientId());
            infoAndDiagnosisBO.setUcPatientId(medicationRecomInfo.getUcPatientId());
            infoAndDiagnosisBO.setPatientName(medicationRecomInfo.getPatientName());
            infoAndDiagnosisBO.setPatientAge(medicationRecomInfo.getPatientAge());
            infoAndDiagnosisBO.setPatientAgeUnit(medicationRecomInfo.getPatientAgeUnit());
            String genderStr = Optional.ofNullable(medicationRecomInfo.getPatientGender()).map(String::valueOf).orElse(null);
            infoAndDiagnosisBO.setGenderStr(genderStr);
        }
        if (CollectionUtils.isNotEmpty(recomDiagnoses)) {
            List<PatientInfoAndDiagnosisBO.DiagnosisBO> diagnosisBOList = Lists.newArrayListWithCapacity(recomDiagnoses.size());
            List<PatientInfoAndDiagnosisBO.DiagnosisBO> chineseDiagnosis = Lists.newArrayListWithCapacity(recomDiagnoses.size());
            List<PatientInfoAndDiagnosisBO.DiagnosisBO> westernDiagnosis = Lists.newArrayListWithCapacity(recomDiagnoses.size());
            //中医诊断版本兼容处理
//            boolean isGb21Diagnosis = MedicationRecom.RECOM_TYPE_CHINESE == recomType && RecomUtil.checkDiagnosisVersion();
            Set<Long> ids = recomDiagnoses.stream().filter(d -> ObjectUtil.equals(d.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS)).map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(Collectors.toSet());
            List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(ids);
            Map<Long, String> chineseDiagnosesMap = chineseDiagnoses.stream().collect(Collectors.toMap(ChineseDiagnosis::getId, ChineseDiagnosis::getGb21Name));
            for (DrMedicationRecomDiagnosis recomDiagnosis : recomDiagnoses) {
                Integer diagnosisType = recomDiagnosis.getDiagnosisType();
                PatientInfoAndDiagnosisBO.DiagnosisBO bo = new PatientInfoAndDiagnosisBO.DiagnosisBO();
                bo.setId(recomDiagnosis.getDiagnosisId());
                bo.setName(recomDiagnosis.getName());
                bo.setRemark(recomDiagnosis.getRemark());
                if (ObjectUtil.equals(diagnosisType, DiagnosisConstant.CHINESE_DIAGNOSIS)) {
                    String chineseDiagnosisName = chineseDiagnosesMap.get(recomDiagnosis.getDiagnosisId());
                    if (StrUtil.isNotEmpty(chineseDiagnosisName)) {
                        bo.setName(chineseDiagnosisName);
                    }
                    chineseDiagnosis.add(bo);
                } else if (ObjectUtil.equals(diagnosisType, DiagnosisConstant.DIAGNOSIS)) {
                    westernDiagnosis.add(bo);
                }
                if (ObjectUtil.equals(recomType, diagnosisType) || ObjectUtil.equals(0, diagnosisType) || ObjectUtil.isNull(diagnosisType)) {
                    diagnosisBOList.add(bo);
                }
            }
            infoAndDiagnosisBO.setDiagnosisBOList(diagnosisBOList);
            infoAndDiagnosisBO.setChineseDiagnosis(chineseDiagnosis);
            infoAndDiagnosisBO.setWesternDiagnosis(westernDiagnosis);
            infoAndDiagnosisBO.setRemark(medicationRecom.getRemark());
            infoAndDiagnosisBO.setMainComplaint(medicationRecom.getMainComplaint());
        }
        return infoAndDiagnosisBO;
    }

    @Override
    public PatientInfoAndDiagnosisBO findLastDiagnosisListAndPatientInfo(Long doctorId, Long ucPatientId, Integer ifChinese, Integer businessType) {
        return this.findLastDiagnosisListAndPatientInfoV2(doctorId, ucPatientId, ifChinese, businessType, null);
    }

    @Override
    public UsageBO findLastRecomUsage(Long doctorId, Long patientId, Integer recomType) throws BusinessException {
        MedicationRecom medicationRecom =  medicationRecomMapper.getLastChineseUsage(recomType, doctorId, patientId);
        UsageBO bo = new UsageBO();
        if (ObjectUtil.isNull(medicationRecom)) {
            return bo;
        }
        String usageDosage = medicationRecom.getUsageDosage();
        if (StrUtil.isEmpty(usageDosage) || usageDosage.contains("勺")) {
            return bo;
        }
        return JSONObject.parseObject(medicationRecom.getUsageDosage(), UsageBO.class);
    }

    @Override
    public List<DiagnosisBO> getChineseDiagnosisByIds(List<Long> diagnosisIds) {
        List<DiagnosisBO> boList = new ArrayList<>();
        List<ChineseDiagnosis> drStandardDiagnoses = chineseDiagnosisDao.findByIds(new HashSet<>(diagnosisIds));
        if (CollectionUtils.isEmpty(drStandardDiagnoses)){
            return boList;
        }
        drStandardDiagnoses.forEach(drStandardDiagnosis -> {
            DiagnosisBO bo = new DiagnosisBO();
            bo.setId(drStandardDiagnosis.getId());
            bo.setName(drStandardDiagnosis.getGb21Name());
            boList.add(bo);
        });
        return boList;
    }

    /**
     * 批量保存诊断信息
     *
     * @param drStandardDiagnosisList
     * @author liuqiuyi
     * @date 2023/5/17 15:50
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveWesternDiagnosis(List<DrStandardDiagnosis> drStandardDiagnosisList) {
        if (CollectionUtils.isEmpty(drStandardDiagnosisList)) {
            LOGGER.info("要保存的数据为空，不处理");
            return;
        }
        // jpa 的代码，改不动唉
        drStandardDiagnosisList.forEach(drStandardDiagnosis -> standardDiagnosisDao.save(drStandardDiagnosis));
    }

    /**
     * 根据版本号查询最新的西医诊断
     *
     * @param dataVersion
     * @author liuqiuyi
     * @date 2023/5/17 17:15
     */
    @Override
    public List<DrStandardDiagnosis> queryByDataVersion(Integer dataVersion) {
        if (Objects.isNull(dataVersion)) {
            LOGGER.error("查询参数为空，不处理");
            return Lists.newArrayList();
        }
        return standardDiagnosisDao.queryByDataVersion(dataVersion);
    }

    /**
     * 根据名称查询最新的诊断信息
     *
     * @param oldDiagnosisNameList
     * @author liuqiuyi
     * @date 2023/5/17 17:15
     */
    @Override
    public List<DrStandardDiagnosis> queryLatestDiagnosisByName(Set<String> oldDiagnosisNameList) {
        return standardDiagnosisDao.queryLatestDiagnosisByName(oldDiagnosisNameList, DiagnosisEnum.WESTERN_DIAGNOSIS_ICD10.getDataVersion());
    }

    /**
     * 根据名称查询所有的诊断，不区分新老版本的数据
     *
     * @author liuqiuyi
     * @date 2023/5/25 1:36
     */
    @Override
    public List<DrStandardDiagnosis> queryAllByName(Set<String> nameList) {
        return standardDiagnosisDao.queryAllByName(nameList);
    }

    @Override
    public List<ABCUtil.ABCVO<ActivityDiagnosisVO>> getAllActivityDiagnosisList(Long doctorId, Boolean historyFlag) throws Exception {
        Integer agencyId = doctorFeignClient.getDoctorAgencyId(doctorId);
        Integer statusFlag;
        if (null == historyFlag || historyFlag.equals(Boolean.FALSE)) {
            statusFlag = ActivityTemplateConstant.COMMON_TEMPLATE_STATUS;
        } else {
            statusFlag = ActivityTemplateConstant.STOP_TEMPLATE_STATUS;
        }
        List<ActivityDiagnosisVO> list = prescriptionRecomDiagnosisMapper.selectActivityDiagnosis(agencyId, null, statusFlag, doctorId);
        return ABCUtil.toABC(list, "diagnosisName", ActivityDiagnosisVO.class);
    }

    @Override
    public List<ActivityDiagnosisVO> searchActivityDiagnosis(Long doctorId, String diagnosisName, Boolean historyFlag) {
        Integer agencyId = doctorFeignClient.getDoctorAgencyId(doctorId);
        Integer statusFlag;
        if (null == historyFlag || historyFlag.equals(Boolean.FALSE)) {
            statusFlag = ActivityTemplateConstant.COMMON_TEMPLATE_STATUS;
        } else {
            statusFlag = ActivityTemplateConstant.STOP_TEMPLATE_STATUS;
        }
        return prescriptionRecomDiagnosisMapper.selectActivityDiagnosis(agencyId, diagnosisName, statusFlag, doctorId);
    }

    @Override
    public PageResult<Diagnosis> searchDiagnosis(String keyword, Integer chineseMedicine, PageParamVO paramVO) {
        LOGGER.info("searchDiagnosis param, keyword:{}, chineseMedicine:{}, paramVo:{}", keyword, chineseMedicine, paramVO);

        // 当关键为空时，返回空信息，不进行搜索
        if (!org.springframework.util.StringUtils.hasText(keyword)) {
            return new PageResult<>(new ArrayList<>(), 0, paramVO.getNum(), paramVO.getPage());
        }

        PageVO<DiagnosisVO> page = null;
        if (chineseMedicine == -1) {
            PageVO<DiagnosisVO> westPage = searchDiagnosisList(null, keyword, null, paramVO);
            PageVO<DiagnosisVO> chinesePage = chineseDiagnosisService.searchDiagnosisList(null, keyword, null, paramVO);
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            diagnosisVOList.addAll(westPage.getResult());
            diagnosisVOList.addAll(chinesePage.getResult());

            //诊断按搜索权重排序
            diagnosisVOList = CollUtil.sort(diagnosisVOList, (x, y) -> y.getScore().compareTo(x.getScore()));

            int westPageTotalCount = westPage.getTotalCount();
            int chinesePageTotalCount = chinesePage.getTotalCount();
            int totalCount = westPageTotalCount + chinesePageTotalCount;

            page = PageVO.newBuilder().pageNo(paramVO.getPage()).pageSize(paramVO.getNum()).totalCount(totalCount).result(diagnosisVOList).build();
        } else if (chineseMedicine == null || chineseMedicine != 1) {
            page = searchDiagnosisList(null, keyword, null, paramVO);
        } else {
            page = chineseDiagnosisService.searchDiagnosisList(null, keyword, null, paramVO);
        }
        List<DiagnosisVO> diagnosisVOList = page.getResult();
        if (CollectionUtils.isNotEmpty(diagnosisVOList)) {
            List<Diagnosis> diagnoses = BeanUtil.copyToList(diagnosisVOList, Diagnosis.class);
            return new PageResult<>(diagnoses, page.getTotalCount(), paramVO.getNum(), paramVO.getPage());
        }
        return new PageResult<>(new ArrayList<>(), 0, paramVO.getNum(), paramVO.getPage());
    }

    @Override
    public Map<Date, List<com.drstrong.health.common.vo.recom.DiagnosisVO>> recentDiagnosisInfo(Long ucDoctorId, Long ucPatientId) {
        HashMap<Date, List<com.drstrong.health.common.vo.recom.DiagnosisVO>> result = Maps.newHashMap();
        Long recomId = medicationRecomMapper.getRecentDiagnosisInfo(ucDoctorId, ucPatientId);
        if (Objects.isNull(recomId)) {
            return result;
        }
        MedicationRecom medicationRecom = medicationRecomMapper.selectById(recomId);
        List<DrMedicationRecomDiagnosis> recomDiagnoses = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recomId);
        List<com.drstrong.health.common.vo.recom.DiagnosisVO> diagnosisVOList = Optional.ofNullable(recomDiagnoses).orElse(Lists.newArrayList()).stream()
                .map(s -> {
            com.drstrong.health.common.vo.recom.DiagnosisVO diagnosisVO = new com.drstrong.health.common.vo.recom.DiagnosisVO();
            diagnosisVO.setId(s.getDiagnosisId());
            diagnosisVO.setName(s.getName());
            diagnosisVO.setDiagnosisType(s.getDiagnosisType());
            return diagnosisVO;
        }).collect(Collectors.toList());
        result.put(medicationRecom.getCreatedAt(), diagnosisVOList);
        return result;
    }

    @Override
    public List<DiagnosisVO> selectAllList(List<String> keyList) {
        List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
        List<DrStandardDiagnosis> drStandardDiagnoses = queryLatestDiagnosisByName(new HashSet<>(keyList));
        for (DrStandardDiagnosis drStandardDiagnosis : drStandardDiagnoses) {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(drStandardDiagnosis.getId());
            diagnosisVO.setName(drStandardDiagnosis.getName());
            diagnosisVO.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
            diagnosisVOList.add(diagnosisVO);
        }
        List<ChineseDiagnosis> chineseDiagnosisGb21List = chineseDiagnosisDao.findByGb21DiagnosisNames(keyList);
        List<ChineseDiagnosis> chineseDiagnosisList = chineseDiagnosisDao.findByNames(keyList);
        for (ChineseDiagnosis chineseDiagnosis : chineseDiagnosisGb21List) {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(chineseDiagnosis.getId());
            diagnosisVO.setName(chineseDiagnosis.getGb21Name());
            diagnosisVO.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            diagnosisVOList.add(diagnosisVO);
        }
        for (ChineseDiagnosis chineseDiagnosis : chineseDiagnosisList) {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(chineseDiagnosis.getId());
            diagnosisVO.setName(chineseDiagnosis.getName());
            diagnosisVO.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            diagnosisVOList.add(diagnosisVO);
        }
        return diagnosisVOList.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public Map<Long, com.drstrong.health.common.vo.recom.DiagnosisVO> queryDiagnosisMapByIdList(List<Long> idList) {
        return standardDiagnosisDao.queryDiagnosisMapByIdList(idList);
    }

    @Override
    public List<com.drstrong.health.common.vo.recom.DiagnosisVO> selectDiagnosisVOList(String searchKey) {
        List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
        List<DrStandardDiagnosis> drStandardDiagnosisList = drStandardDiagnosisMapper.selectDiagnosisByName(searchKey);
        for (DrStandardDiagnosis drStandardDiagnosis : drStandardDiagnosisList) {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(drStandardDiagnosis.getId());
            diagnosisVO.setName(drStandardDiagnosis.getName());
            diagnosisVO.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
            diagnosisVOList.add(diagnosisVO);
        }
        List<ChineseDiagnosis> chineseDiagnosisGb21List = chineseDiagnosisMapper.selectChineseDiagnosisByName(searchKey);
        for (ChineseDiagnosis chineseDiagnosis : chineseDiagnosisGb21List) {
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            diagnosisVO.setId(chineseDiagnosis.getId());
            diagnosisVO.setName(chineseDiagnosis.getGb21Name());
            diagnosisVO.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            diagnosisVOList.add(diagnosisVO);
        }
        return BeanUtil.copyToList(diagnosisVOList, com.drstrong.health.common.vo.recom.DiagnosisVO.class);
    }

    @Override
    public DiagnosisRationalityResponse checkDiagnosisRationality(QueryDiagnosisRationalityReq req) {
        DiagnosisRationalityResponse response = new DiagnosisRationalityResponse();

        // 参数校验：如果请求为空、诊断列表为空或患者性别为空，直接返回空响应
        if (ObjectUtil.isNull(req) || CollUtil.isEmpty(req.getDiagnosisList()) || ObjectUtil.isNull(req.getPatientGender())) {
            return response;
        }

        Integer patientGender = req.getPatientGender();
        List<com.drstrong.health.common.vo.recom.DiagnosisVO> genderNotCompliantDiagnosis = new ArrayList<>();
        List<com.drstrong.health.common.vo.recom.DiagnosisDTO> diagnosisList = req.getDiagnosisList();

        // 检查常规诊断与性别是否匹配
        checkDiagnosisGenderMatch(
                diagnosisList,
                DiagnosisConstant.DIAGNOSIS,
                patientGender,
                genderNotCompliantDiagnosis,
                id -> standardDiagnosisDao.findByIds(Sets.newHashSet(id)),
                DrStandardDiagnosis::getId,
                DrStandardDiagnosis::getName
        );

        // 检查中医诊断与性别是否匹配
        checkDiagnosisGenderMatch(
                diagnosisList,
                DiagnosisConstant.CHINESE_DIAGNOSIS,
                patientGender,
                genderNotCompliantDiagnosis,
                id -> chineseDiagnosisDao.findByIds(Sets.newHashSet(id)),
                ChineseDiagnosis::getId,
                ChineseDiagnosis::getName
        );
        response.setGenderNotCompliantDiagnosis(genderNotCompliantDiagnosis);
        return response;
    }

    /**
     * 通用方法：检查诊断与性别是否匹配
     *
     * @param diagnosisList 诊断列表
     * @param diagnosisType 诊断类型
     * @param patientGender 患者性别
     * @param resultList    不匹配的诊断结果列表
     * @param dataLoader    数据加载器，根据ID查询诊断信息
     * @param idGetter      ID获取器
     * @param nameGetter    名称获取器
     * @param <T>           诊断数据类型
     */
    private <T> void checkDiagnosisGenderMatch(
            List<com.drstrong.health.common.vo.recom.DiagnosisDTO> diagnosisList,
            Integer diagnosisType,
            Integer patientGender,
            List<com.drstrong.health.common.vo.recom.DiagnosisVO> resultList,
            Function<List<Long>, List<T>> dataLoader,
            Function<T, Long> idGetter,
            Function<T, String> nameGetter
    ) {
        // 筛选出指定类型的诊断
        List<Long> diagnosisIds = diagnosisList.stream()
                .filter(dto -> diagnosisType.equals(dto.getDiagnosisType()))
                .map(com.drstrong.health.common.vo.recom.DiagnosisDTO::getDiagnosisId)
                .distinct()
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(diagnosisIds)) {
            return;
        }

        // 查询诊断详情并检查性别适配性
        Map<Long, T> diagnosisMap = dataLoader.apply(diagnosisIds).stream().collect(Collectors.toMap(idGetter, Function.identity(), (k1, k2) -> k1));
        diagnosisIds.forEach(diagnosisId -> {
            T diagnosis = diagnosisMap.getOrDefault(diagnosisId, null);
            if (Objects.isNull(diagnosis)) {
                return;
            }
            String adaptationGenderJson = getAdaptationGenderJson(diagnosis);
            if (StrUtil.isNotEmpty(adaptationGenderJson)) {
                List<Integer> adaptationGenders = JSONUtil.toList(adaptationGenderJson, Integer.class);
                if (!adaptationGenders.contains(patientGender)) {
                    com.drstrong.health.common.vo.recom.DiagnosisVO diagnosisVO = com.drstrong.health.common.vo.recom.DiagnosisVO.builder()
                            .diagnosisType(diagnosisType)
                            .id(idGetter.apply(diagnosis))
                            .name(nameGetter.apply(diagnosis))
                            .build();
                    resultList.add(diagnosisVO);
                }
            }
        });
    }

    /**
     * 获取诊断的适配性别JSON字符串
     * 这里使用反射简化不同类型的处理，也可以使用策略模式替代
     */
    private <T> String getAdaptationGenderJson(T diagnosis) {
        if (diagnosis instanceof DrStandardDiagnosis) {
            return ((DrStandardDiagnosis) diagnosis).getAdaptationGender();
        } else if (diagnosis instanceof ChineseDiagnosis) {
            return ((ChineseDiagnosis) diagnosis).getAdaptationGender();
        }
        return null;
    }

    @Override
    public Map<String, com.drstrong.health.common.vo.recom.DiagnosisVO> convertDiagnosisData(ConvertDiagnosisDataVO convertDiagnosisDataVO) {
        if (ObjectUtil.isNull(convertDiagnosisDataVO)) {
            return Maps.newHashMap();
        }

        String diagnosisInfo = convertDiagnosisDataVO.getDiagnosisInfo();
        String chineseDiagnosisInfo = convertDiagnosisDataVO.getChineseDiagnosisInfo();

        List<String> diagnosisStr = new ArrayList<>();
        List<String> chineseDiagnosisStr = new ArrayList<>();

        // 解析西医诊断信息
        if (StrUtil.isNotEmpty(diagnosisInfo)) {
            diagnosisStr.addAll(Arrays.asList(diagnosisInfo.split("//")));
        }

        // 解析中医诊断信息
        if (StrUtil.isNotEmpty(chineseDiagnosisInfo)) {
            chineseDiagnosisStr.addAll(Arrays.asList(chineseDiagnosisInfo.split("//")));
        }

        // 获取诊断信息
        List<DrStandardDiagnosis> drStandardDiagnoses = this.queryLatestDiagnosisByName(new HashSet<>(diagnosisStr));
        // 获取证型信息
        List<ChineseDiagnosis> chineseDiagnosisGb21List = chineseDiagnosisDao.findByGb21DiagnosisNames(chineseDiagnosisStr);
        List<ChineseDiagnosis> chineseDiagnosisList = chineseDiagnosisDao.findByNames(chineseDiagnosisStr);

        Map<String, com.drstrong.health.common.vo.recom.DiagnosisVO> diagnosisVOMap = new HashMap<>();

        // 处理西医诊断
        drStandardDiagnoses.forEach(dr -> {
            com.drstrong.health.common.vo.recom.DiagnosisVO vo = new com.drstrong.health.common.vo.recom.DiagnosisVO();
            vo.setId(dr.getId());
            vo.setName(dr.getName());
            vo.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
            diagnosisVOMap.put(vo.getName() + "_" + vo.getDiagnosisType(), vo);
        });

        // 处理中医诊断（通过GB21名称）
        chineseDiagnosisGb21List.forEach(ch -> {
            com.drstrong.health.common.vo.recom.DiagnosisVO vo = new com.drstrong.health.common.vo.recom.DiagnosisVO();
            vo.setId(ch.getId());
            vo.setName(ch.getName());
            vo.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            vo.setGb21DiagnosisName(ch.getGb21Name());
            diagnosisVOMap.put(vo.getGb21DiagnosisName() + "_" + vo.getDiagnosisType(), vo);
        });

        // 处理中医诊断（通过普通名称）
        chineseDiagnosisList.forEach(ch -> {
            com.drstrong.health.common.vo.recom.DiagnosisVO vo = new com.drstrong.health.common.vo.recom.DiagnosisVO();
            vo.setId(ch.getId());
            vo.setName(ch.getName());
            vo.setDiagnosisType(DiagnosisConstant.CHINESE_DIAGNOSIS);
            vo.setGb21DiagnosisName(ch.getGb21Name());
            diagnosisVOMap.put(vo.getName() + "_" + vo.getDiagnosisType(), vo);
        });

        return diagnosisVOMap;
    }
}


