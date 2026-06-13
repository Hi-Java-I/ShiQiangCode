package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.prescription.WesternCustomPrescriptionQueryVO;
import com.drstrong.health.order.constants.constant.AgencyConstant;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.ProductBoxBO;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import com.naiterui.ehp.bp.bo.doctor.DoctorLabelBO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.dao.IDrCommonPrescriptionDao;
import com.naiterui.ehp.bs.recommend.dao.IDrCommonPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IDrCommonPrescriptionDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dao.IDrStandardDiagnosisDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.CommonPrescriptionGroupMapper;
import com.naiterui.ehp.bs.recommend.mapper.DrCommonPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IRemoter;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.service.IDrCommonPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.diagnosis.DiagnosisManageService;
import com.naiterui.ehp.bs.recommend.vo.DrCommonPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.HotRecomDetailVO;
import com.naiterui.ehp.bs.recommend.vo.HotRecomInfoVO;
import com.naiterui.ehp.bs.recommend.vo.HotRecomSkuVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.CmsCommonPrescriptionVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class DrCommonPrescriptionServiceImpl implements IDrCommonPrescriptionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrCommonPrescriptionServiceImpl.class);

    private static String RECOM_DELETE_DIAGNOSE_TIP = ConfigUtil.getString("recom.delete.diagnose.tip");
    //表示需要删除非标准诊断
    private static int OPERATIONTYPE_TYPE_DELETE = 2;
    private static final Integer pageSize = 1000;
    /**
     * 中药常用处方
     */
    private static final Integer CHINESE_COMMON_PRESCRIPTION_TYPE = 0;
    /**
     * 西药常用处方
     */
    private static final Integer WESTERN_COMMON_PRESCRIPTION_TYPE = 1;
    @Autowired
    private IDrCommonPrescriptionDao drCommonPrescriptionDao;
    @Autowired
    private IDrCommonPrescriptionDetailDao drCommonPrescriptionDetailDao;
    @Autowired
    private IDrCommonPrescriptionDiagnosisDao drCommonPrescriptionDiagnosisDao;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IDrDiagnosisService diagnosisService;
    @Autowired
    private IDrStandardDiagnosisDao standardDiagnosisDao;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private MedicationRecomMapper medicationRecomMapper;
    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Resource
    private CommonPrescriptionGroupMapper  commonPrescriptionGroupMapper;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Resource
    private DiagnosisManageService diagnosisManageService;
    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;
    @Resource
    private ProductFeignPlus productFeignPlus;
    @Resource
    private HealthMallConfig healthMallConfig;
    @Resource
    private DrCommonPrescriptionMapper drCommonPrescriptionMapper;



    @Override
    public PageVO<HotRecomInfoVO> getDrCommonPrescriptionInfo(Long doctorId, int page, int num, int offset) {

        Page<DrCommonPrescription> commonPrescriptionPage = this.drCommonPrescriptionDao.getDrPageInfo(doctorId, page, num, offset);
        List<HotRecomInfoVO> commonPrescriptionVOList = new ArrayList<>();
        List<DrCommonPrescription> dcpList = commonPrescriptionPage.getResult();

        if (!dcpList.isEmpty()) {
            List<HotRecomSkuVO> skus = null;

            for (DrCommonPrescription dcp : dcpList) {
                // 创建医生常用处方VO
                HotRecomInfoVO hotRecomInfoVO = new HotRecomInfoVO();

                Long id = dcp.getId();
                List<DrCommonPrescriptionDetail> detailList = this.drCommonPrescriptionDao.getCommonPrescriptionDetailList(id);
                if (!detailList.isEmpty()) {// 常用处方详情VO赋值
                    skus = new ArrayList<>();
                    for (DrCommonPrescriptionDetail detail : detailList) {

                        HotRecomSkuVO skuVO = new HotRecomSkuVO();
                        skuVO.setName(detail.getName());
                        skuVO.setQuantity(detail.getQuantity());
                        skuVO.setSkuId(detail.getSkuId());

                        skus.add(skuVO);
                    }
                    hotRecomInfoVO.setSkus(skus);
                }

                hotRecomInfoVO.setId(id);
                hotRecomInfoVO.setName(dcp.getName());
                hotRecomInfoVO.setSkuNum(detailList.size());

                // 设置诊断
                String diagnosis = dcp.getDiagnosis();
                if (StringUtils.isNotBlank(diagnosis)) {
                    hotRecomInfoVO.setDiagnosis(JSON.parseArray(diagnosis, String.class));
                }

                commonPrescriptionVOList.add(hotRecomInfoVO);
            }
        }
        return CustomizedPageConvertor.pageConvert(commonPrescriptionPage, commonPrescriptionVOList);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        LOGGER.debug("常用处方删除:{}", id);
        this.drCommonPrescriptionDao.removeCommonPrescription(id);
        this.drCommonPrescriptionDao.removeAllPresriptionDetail(id);
        this.drCommonPrescriptionDao.removeAllPresriptionDiagnosis(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(HotRecomDetailVO hotRecomDetailVO, Long doctorId) throws BusinessException {
        LOGGER.debug("新增常用处方hotRecomDetailVO:[{}]||doctorId:{}", JSON.toJSONString(hotRecomDetailVO), doctorId);
        // 诊断名称
        List<String> diagonsisList = hotRecomDetailVO.getDiagnosis();
        List<String> copyDiagonsisList = new ArrayList<>(diagonsisList);
        List<DrCommonPrescriptionDetailVO> detailList = hotRecomDetailVO.getSkus();

        if (diagonsisList.isEmpty() || detailList.isEmpty()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        //医生端3.5   保存常用处方拦截非标准诊断  created by wanglin 2018-11-28
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null, true);
        if (null == userInfo || null == userInfo.getDoctor()) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        DoctorLabelBO doctorLabelBO = userInfo.getDoctor().getLabel();
        if (doctorLabelBO != null && doctorLabelBO.getDiagnosis()) {
            RecomDiagnosisBO recomDiagnosisBO = this.diagnosisService.getStandardDiagnosis(diagonsisList);
            if (StringUtils.isNotBlank(recomDiagnosisBO.getDiagnoseDeleteTip())) {
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXIST_CUSTOMER);
            }
        }
        String diagnosis = "";
        if (!diagonsisList.isEmpty()) {
            diagnosis = JSON.toJSONString(diagonsisList);
            // 更新诊断库
            this.diagnosisService.updateCommonDiagnosis(doctorId, diagonsisList);
        }
        // 创建常用处方并赋值
        DrCommonPrescription commonPrescription = new DrCommonPrescription();
        commonPrescription.setName(hotRecomDetailVO.getName());
        commonPrescription.setRemark(hotRecomDetailVO.getRemark());
        commonPrescription.setCreatedAt(new Date());
        commonPrescription.setChangedAt(new Date());
        commonPrescription.setDoctorId(doctorId);
        commonPrescription.setDiagnosis(diagnosis);
        commonPrescription.setCreatedBy("system");
        commonPrescription.setVersion(0);
        commonPrescription.setFrequency(0);
        //分组id
        if(hotRecomDetailVO.getGroupId()!=null){
            commonPrescription.setGroupId(hotRecomDetailVO.getGroupId());
        }else {
            commonPrescription.setGroupId(0L);
        }
        //分组名称
        if(StringUtils.isNotBlank(hotRecomDetailVO.getGroupName())){
            commonPrescription.setGroupName(hotRecomDetailVO.getGroupName());
        }else {
            commonPrescription.setGroupName("未分组");
        }
        //推荐方id
        if(hotRecomDetailVO.getPrescriptionId()!=null){
            commonPrescription.setPrescriptionId(hotRecomDetailVO.getPrescriptionId());
        }else {
            commonPrescription.setPrescriptionId(0L);
        }
        // 保存常用处方，返回处方id
        Long id = this.drCommonPrescriptionDao.saveCommonPrescription(commonPrescription);
        // 保存常用方诊断
        saveCommonPrescriptionDiagnoses(id, copyDiagonsisList);
        if (!detailList.isEmpty()) {
            DrCommonPrescriptionDetail commonPrescriptionDetail = null;
            for (DrCommonPrescriptionDetailVO detailVO : detailList) {
                commonPrescriptionDetail = new DrCommonPrescriptionDetail();
                BeanUtils.copyProperties(detailVO, commonPrescriptionDetail);
                if (detailVO.getSkuId() == null) {
                    commonPrescriptionDetail.setSkuId(0L);
                }
                commonPrescriptionDetail.setPrescriptionId(id);
                commonPrescriptionDetail.setVersion(0);
                commonPrescriptionDetail.setCreatedAt(new Date());
                // 保存常用处方详情
                this.drCommonPrescriptionDetailDao.save(commonPrescriptionDetail);
            }
        }
    }

    /**
     * 校验诊断在最新的icd-10中是否存在，否则报错
     *
     * @author liuqiuyi
     * @date 2023/5/23 20:13
     */
    @Override
    public void checkDiagonsisIsLatestVersion(List<String> diagonsisList) {
        if (CollectionUtils.isEmpty(diagonsisList)) {
            return;
        }
        Set<String> latestWesternDiagnosisList = diagnosisManageService.queryLatestWesternDiagnosisByNames(Sets.newHashSet(diagonsisList));
        String notIcd10DiagonsisNames = diagonsisList.stream()
                .filter(diagonsisName -> !latestWesternDiagnosisList.contains(diagonsisName))
                .collect(Collectors.joining("；"));
        if (StringUtils.isNotBlank(notIcd10DiagonsisNames)) {
            String errorMsg = notIcd10DiagonsisNames + " 与icd-10无法匹配成功，请重新选择";
            throw new BusinessException(ExceptionCodes.OLD_DIAGNOSIS_CODE, errorMsg);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(HotRecomDetailVO hotRecomDetailVO, Long doctorId) throws BusinessException {
        LOGGER.debug("新增常用处方hotRecomDetailVO:[{}]||doctorId:{}", JSON.toJSONString(hotRecomDetailVO), doctorId);
        Long id = hotRecomDetailVO.getId();
        List<String> diagonsisList = hotRecomDetailVO.getDiagnosis();
        List<String> copyDiagonsisList = new ArrayList<>(diagonsisList);
        List<DrCommonPrescriptionDetailVO> detailList = hotRecomDetailVO.getSkus();
        if (diagonsisList.isEmpty() || detailList.isEmpty()) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        //医生端3.5   保存常用处方拦截非标准诊断  created by wanglin 2018-11-28
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null, true);
        if (null == userInfo || null == userInfo.getDoctor()) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        DoctorLabelBO doctorLabelBO = userInfo.getDoctor().getLabel();
        if (doctorLabelBO != null && doctorLabelBO.getDiagnosis()) {
            RecomDiagnosisBO recomDiagnosisBO = this.diagnosisService.getStandardDiagnosis(diagonsisList);
            if (StringUtils.isNotBlank(recomDiagnosisBO.getDiagnoseDeleteTip())) {
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXIST_CUSTOMER);
            }
        }
        String diagnosis = "";
        if (!diagonsisList.isEmpty()) {
            diagnosis = JSON.toJSONString(diagonsisList);
            // 更新诊断库
            this.diagnosisService.updateCommonDiagnosis(doctorId, diagonsisList);
        }

        DrCommonPrescription prescription = this.drCommonPrescriptionDao.getCommonPrescription(id);
        if (prescription == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        prescription.setName(hotRecomDetailVO.getName());
        prescription.setRemark(hotRecomDetailVO.getRemark());
        prescription.setChangedAt(new Date());
        prescription.setDiagnosis(diagnosis);
        prescription.setChangedBy("system");
        if(hotRecomDetailVO.getGroupId()!=null){
            prescription.setGroupId(hotRecomDetailVO.getGroupId());
        }
        if(StringUtils.isNotBlank(hotRecomDetailVO.getGroupName())){
            prescription.setGroupName(hotRecomDetailVO.getGroupName());
        }

        // 常用处方更新
        this.drCommonPrescriptionDao.update(prescription);
        //常用处方诊断更新（先删除，再添加新的）
        this.drCommonPrescriptionDao.removeAllPresriptionDiagnosis(id);
        saveCommonPrescriptionDiagnoses(id, copyDiagonsisList);
        // 常用处方详情更新操作
        if (!detailList.isEmpty()) {
            // 获取该处方下所有处方详情id
            List<Long> stockList = new ArrayList<>();
            List<DrCommonPrescriptionDetail> commonList = this.drCommonPrescriptionDao.getCommonPrescriptionDetailList(id);
            for (DrCommonPrescriptionDetail drCommonPrescriptionDetail : commonList) {
                stockList.add(drCommonPrescriptionDetail.getId());
            }

            List<Long> newList = new ArrayList<>();
            for (DrCommonPrescriptionDetailVO detailVO : detailList) {
                Long detailVoId = detailVO.getId();
                if (detailVoId != null) {
                    newList.add(detailVO.getId());
                }
            }

            Collection<?> collection = CollectionUtils.subtract(stockList, newList);

            // 取出需要删除的处方详情id
            // 删除动作
            if (!collection.isEmpty()) {
                for (Object aCollection : collection) {
                    Long ids = (Long) aCollection;
                    DrCommonPrescriptionDetail detailInfo = this.drCommonPrescriptionDao.getPrescriptionDetailInfo(ids);
                    if (detailInfo != null) {
                        this.drCommonPrescriptionDao.removePresriptionDetail(ids);
                    }
                }
            }

            DrCommonPrescriptionDetail commonPrescriptionDetail = null;
            for (DrCommonPrescriptionDetailVO detailVO : detailList) {
                commonPrescriptionDetail = new DrCommonPrescriptionDetail();
                BeanUtils.copyProperties(detailVO, commonPrescriptionDetail);
                Long dId = detailVO.getId();
                // 保存常用处方详情
                if (dId == null || dId == 0) {
                    commonPrescriptionDetail.setPrescriptionId(id);
                    commonPrescriptionDetail.setVersion(0);
                    commonPrescriptionDetail.setCreatedAt(new Date());
                    if (detailVO.getSkuId() == null) {
                        commonPrescriptionDetail.setSkuId(0L);
                    }
                    this.drCommonPrescriptionDetailDao.save(commonPrescriptionDetail);
                } else {// 否则更新常用处方详情
                    DrCommonPrescriptionDetail detailInfo = this.drCommonPrescriptionDao.getPrescriptionDetailInfo(dId);
                    if (detailInfo != null) {
                        BeanUtils.copyProperties(detailVO, detailInfo);
                        detailInfo.setChangedAt(new Date());
                        this.drCommonPrescriptionDetailDao.save(detailInfo);
                    }
                }
            }
        } else {
            this.drCommonPrescriptionDao.removeAllPresriptionDetail(id);
        }
    }

    private void saveCommonPrescriptionDiagnoses(Long id, List<String> diagnosisList) {
        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.getDiagnosisByNames(diagnosisList);
        if (CollectionUtils.isNotEmpty(diagnosisBOList)) {
            List<DrCommonPrescriptionDiagnosis> drCommonPrescriptionDiagnoses = new ArrayList<>();
            for (DiagnosisBO bo : diagnosisBOList) {
                DrCommonPrescriptionDiagnosis commonPrescriptionDiagnosis = new DrCommonPrescriptionDiagnosis(id, bo.getId(), bo.getName());
                drCommonPrescriptionDiagnoses.add(commonPrescriptionDiagnosis);
            }
            medicationRecomMapper.insertDrCommonPrescriptionDiagnosisBatch(drCommonPrescriptionDiagnoses);
        }
    }

    /**
     * 去掉数字后多余的0
     *
     * @return
     */

    public String subZeroAndDot(String s) {
        if (StringUtils.isNotBlank(s)) {
            if (s.indexOf(".") > 0) {
                s = s.replaceAll("0+?$", "");// 去掉多余的0
                s = s.replaceAll("[.]$", "");// 如最后一位是.则去掉
            }
        }
        return s;
    }


    @Override
    @Transactional
    public HotRecomDetailVO detail(Long id, Long doctorId) throws BusinessException {
        HotRecomDetailVO hotRecomDetailVO = new HotRecomDetailVO();
        DrCommonPrescription drCommonPrescription = this.drCommonPrescriptionDao.getCommonPrescription(id);
        if (drCommonPrescription == null || !drCommonPrescription.getDoctorId().equals(doctorId)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<DrCommonPrescriptionDetail> detailList = this.drCommonPrescriptionDao.getCommonPrescriptionDetailList(id);
        List<DrCommonPrescriptionDetailVO> detailInfoVOS = new ArrayList<>();
        BeanUtil.copyList(detailList, detailInfoVOS, DrCommonPrescriptionDetailVO.class);
        // 查询商品信息
        Map<Long, ProductBoxBO> skuMap = Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (DrCommonPrescriptionDetail detail : detailList) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getSkuId())
                        .quantity(detail.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(doctorFeignClient.getDoctorAgencyId(doctorId))
                    .enableCompatibleOld(Boolean.TRUE)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            List<ProductBoxBO> productBoxBOList = productBussinessRemoteApi.getProductList(recommendSkuRequest).getData();
            skuMap = productBoxBOList.stream().collect(Collectors.toMap(ProductBoxBO::getId, Function.identity()));
        } else {
            skuMap = this.getSkuMap(detailList.stream().map(DrCommonPrescriptionDetail::getSkuId).collect(Collectors.toList()));
        }

        DecimalFormat priceFormat = new DecimalFormat("##0.00");
        Map<Long, ProductBoxBO> finalSkuMap = skuMap;
        detailInfoVOS.stream().forEach(sku -> {
            ProductBoxBO productBoxBO = finalSkuMap.get(sku.getSkuId());
            if (productBoxBO != null) {
                sku.setSkuId(productBoxBO.getSkuId());
                sku.setSkuCode(productBoxBO.getSkuCode());
                sku.setCommonName(productBoxBO.getCommonName());
                sku.setName(productBoxBO.getName());
                sku.setRecomName(productBoxBO.getRecomName());
                sku.setSalePrice(priceFormat.format(new BigDecimal(productBoxBO.getSalePrice()).divide(new BigDecimal(100))));
                sku.setUsage(productBoxBO.getUsage());
                sku.setSpec(productBoxBO.getSpec());
                sku.setStatus(productBoxBO.getStatus());
                sku.setMedicineAttributeId(productBoxBO.getMedicineAttributeId());
                sku.setSkuLabelInfoVOList(productBoxBO.getSkuLabelInfoVOList());
                if (sku.getDrugCycle()!=null&&0 == sku.getDrugCycle()) {
                    sku.setDrugCycle(null);
                    sku.setDrugCycleUnit(null);
                }
                sku.setImageUrlList(productBoxBO.getImageUrlList());
//                if ("隔日".equals(sku.getDosageCycleUnit())) {
//                    sku.setDosageCycle(sku.getDosageCycle() + 1);
//                }

            }
        });

        String diagnosis = drCommonPrescription.getDiagnosis();
        List<String> diagnosisList = null;
        if (StringUtils.isNotBlank(diagnosis)) {
            diagnosisList = JSON.parseArray(diagnosis, String.class);
        }
        //删除非标准诊断
        this.deleteCustomDiagnose(doctorId, diagnosisList, hotRecomDetailVO, drCommonPrescription);

        hotRecomDetailVO.setSkus(detailInfoVOS);
        hotRecomDetailVO.setDiagnosis(diagnosisList);
        hotRecomDetailVO.setId(id);
        hotRecomDetailVO.setName(drCommonPrescription.getName());
        hotRecomDetailVO.setRemark(drCommonPrescription.getRemark());
        hotRecomDetailVO.setPrescriptionId(drCommonPrescription.getPrescriptionId());
        hotRecomDetailVO.setGroupId(drCommonPrescription.getGroupId());
        hotRecomDetailVO.setGroupName(drCommonPrescription.getGroupName());
        //切割诊断，返回诊断id
        List<DrStandardDiagnosis> drStandardDiagnoses = this.standardDiagnosisDao.findByNames(diagnosisList);
        if(CollectionUtils.isNotEmpty(drStandardDiagnoses)){
            List<DiagnosisVO> list = new ArrayList<>(10);
            for (DrStandardDiagnosis drStandardDiagnosis : drStandardDiagnoses) {
                DiagnosisVO diagnosisVO = new DiagnosisVO();
                diagnosisVO.setId(drStandardDiagnosis.getId());
                diagnosisVO.setName(drStandardDiagnosis.getName());
                list.add(diagnosisVO);
            }
            hotRecomDetailVO.setDiagnosisVOList(list);
        }

        return hotRecomDetailVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveInitDiagnoses() {
        Long count = drCommonPrescriptionDao.getCount();
        int size = (int) (count / pageSize);
        if (count % pageSize != 0) {
            size += 1;
        }
        int pageNo = 1;
        for (int i = 0; i < size; i++) {
            Page<DrCommonPrescription> page = drCommonPrescriptionDao.getPage(pageNo, pageSize);
            if (page.getTotalCount() > 0) {
                List<DrCommonPrescriptionDiagnosis> drCommonPrescriptionDiagnoses = new ArrayList<>();
                List<DrCommonPrescription> records = page.getResult();
                List<Long> idList = records.stream().map(DrCommonPrescription::getId).collect(Collectors.toList());
                List<DrCommonPrescriptionDiagnosis> commonPrescriptionDiagnoses = prescriptionRecommendMapper.getCommonPrescriptionDiagnosesByIdList(idList);
                Map<Long, List<DrCommonPrescriptionDiagnosis>> commonPrescriptionDiagnosesMap=new HashMap<>(16);
                if(CollectionUtils.isNotEmpty(commonPrescriptionDiagnoses)){
                 commonPrescriptionDiagnosesMap = commonPrescriptionDiagnoses.stream()
                        .collect(Collectors.groupingBy(DrCommonPrescriptionDiagnosis::getPrescriptionId));}
                for (DrCommonPrescription commonPrescription : records) {
                    List<DrCommonPrescriptionDiagnosis> prescriptionDiagnoses = commonPrescriptionDiagnosesMap.get(commonPrescription.getId());
                    if (CollectionUtils.isEmpty(prescriptionDiagnoses)) {
                        List<String> diagnosisList = JSON.parseArray(commonPrescription.getDiagnosis(), String.class);
                        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.getDiagnosisByNames(diagnosisList);
                        if (CollectionUtils.isNotEmpty(diagnosisBOList)) {
                            for (DiagnosisBO bo : diagnosisBOList) {
                                DrCommonPrescriptionDiagnosis commonPrescriptionDiagnosis = new DrCommonPrescriptionDiagnosis(commonPrescription.getId(), bo.getId(), bo.getName());
                                drCommonPrescriptionDiagnoses.add(commonPrescriptionDiagnosis);
                            }
                        }
                    }
                }
                if (CollectionUtils.isNotEmpty(drCommonPrescriptionDiagnoses)) {
                    medicationRecomMapper.insertDrCommonPrescriptionDiagnosisBatch(drCommonPrescriptionDiagnoses);
                }
            }
            pageNo += 1;
        }

    }

    private Map<Long, ProductBoxBO> getSkuMap(List<Long> skuIds) {
        // 查询商品信息
        String skuIdStr = StringUtil.convertCollection(skuIds);
        List<ProductBoxBO> productBoxBOS = Lists.newArrayList();
        if (!StringUtils.isBlank(skuIdStr)) {
            productBoxBOS = this.b2cFeignClient.productList(skuIdStr);
        }

        return productBoxBOS.stream().collect(Collectors.toMap(ProductBoxBO::getSkuId, Function.identity()));
    }

    /**
     * 删除非标准诊断
     */
    private void deleteCustomDiagnose(Long doctorId, List<String> diagnosisList,
                                      HotRecomDetailVO drCommonPrescriptionInfoVO,
                                      DrCommonPrescription drCommonPrescription) throws BusinessException {
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null, false);
        if (null == userInfo || null == userInfo.getDoctor()) {
            LOGGER.warn("[常用处方详情] repeat error ; 用户信息异常 : doctorId={}", doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        RecomDoctorBO doctorBO = userInfo.getDoctor();
        DoctorLabelBO doctorLabelBO = doctorBO.getLabel();
        //表示医生是灰度诊断医生
        if (doctorLabelBO != null && doctorLabelBO.getDiagnosis()) {
            if (CollectionUtils.isNotEmpty(diagnosisList)) {
                List<DrStandardDiagnosis> drStandardDiagnoses = this.standardDiagnosisDao.findByNames(diagnosisList);
                if (CollectionUtils.isNotEmpty(drStandardDiagnoses)) {
                    if (drStandardDiagnoses.size() != diagnosisList.size()) {
                        //drCommonPrescriptionInfoVO.setDiagnoseDeleteTip(RECOM_DELETE_DIAGNOSE_TIP);
                        for (DrStandardDiagnosis tempDiagnosis : drStandardDiagnoses) {
                            diagnosisList.remove(tempDiagnosis.getName());
                        }
                    }
                } else {
                    //drCommonPrescriptionInfoVO.setDiagnoseDeleteTip(RECOM_DELETE_DIAGNOSE_TIP);
                }
                //if (StringUtils.isNotBlank(drCommonPrescriptionInfoVO.getDiagnoseDeleteTip())) {
                //    for (String name : diagnosisList) {
                //        LOGGER.info("常用处方删除非标准诊断: doctorId{},name{},recomId{}", doctorId, name, drCommonPrescription.getId());
                //    }
                //    diagnosisList.clear();
                //    String diagnosis = "";
                //    if (!drStandardDiagnoses.isEmpty()) {
                //        for (DrStandardDiagnosis tempDiagnosis : drStandardDiagnoses) {
                //            diagnosisList.add(tempDiagnosis.getName());
                //        }
                //        diagnosis = JSON.toJSONString(diagnosisList);
                //        // 更新诊断库
                //        //diagnosisService.updateCommonDiagnosis(doctorId, diagnosisList);
                //    }
                //    drCommonPrescription.setChangedAt(new Date());
                //    drCommonPrescription.setDiagnosis(diagnosis);
                //    drCommonPrescription.setChangedBy("system");
                //    this.drCommonPrescriptionDao.update(drCommonPrescription);
                //}
            }
        }
    }
    @Override
    public PageVO<CmsCommonPrescriptionVO> pageList(CommonPrescriptonQueryVO commonPrescriptonQueryVO) throws BusinessException {
        IPage<DrCommonPrescription> page = drCommonPrescriptionDao.getPageList(commonPrescriptonQueryVO);
        List<CmsCommonPrescriptionVO> voList = new ArrayList<>();
        List<DrCommonPrescription> list = page.getRecords();
        if (CollectionUtils.isNotEmpty(list)) {
            Set<Long> doctorIds = list.stream().map(t -> t.getDoctorId()).collect(Collectors.toSet());
            Map<Long, String> doctorNamesMap = doctorFeignClient.doctorNames(doctorIds);
            DecimalFormat priceFormat = new DecimalFormat("##0.00");
            for (DrCommonPrescription prescription : list) {
                List<DrCommonPrescriptionDetail> detailList = this.drCommonPrescriptionDao.getCommonPrescriptionDetailList(prescription.getId());
                List<DrCommonPrescriptionDetailVO> detailVOS = new ArrayList<>();
                BeanUtil.copyList(detailList, detailVOS, DrCommonPrescriptionDetailVO.class);
                // 查询商品信息
                Map<Long, ProductBoxBO> skuMap = this.getSkuMap(detailList.stream().map(DrCommonPrescriptionDetail::getSkuId).collect(Collectors.toList()));
                detailVOS.stream().forEach(sku -> {
                    ProductBoxBO productBoxBO = skuMap.get(sku.getSkuId());
                    if (productBoxBO != null) {
                        sku.setCommonName(productBoxBO.getCommonName());
                        sku.setName(productBoxBO.getName());
                        sku.setRecomName(productBoxBO.getRecomName());
                        sku.setSalePrice(priceFormat.format(new BigDecimal(productBoxBO.getSalePrice()).divide(new BigDecimal(100))));
                        sku.setUsage(productBoxBO.getUsage());
                        sku.setSpec(productBoxBO.getSpec());
                        sku.setStatus(productBoxBO.getStatus());
                        sku.setMedicineAttributeId(productBoxBO.getMedicineAttributeId());
                    }
                });
                List<DrCommonPrescriptionDiagnosis> commonPrescriptionDiagnosisList = this.drCommonPrescriptionDao.getCommonPrescriptionDiagnosisList(prescription.getId());
                String diagnoses = commonPrescriptionDiagnosisList.stream().map(DrCommonPrescriptionDiagnosis::getDiagnosisName).collect(Collectors.joining(","));
                CmsCommonPrescriptionVO vo = CmsCommonPrescriptionVO.builder()
                        .id(prescription.getId())
                        .name(prescription.getName())
                        .diagnoses(diagnoses)
                        .doctorId(prescription.getDoctorId())
                        .doctorName(doctorNamesMap.get(prescription.getDoctorId()))
                        .frequency(prescription.getFrequency())
                        .prescriptonId(prescription.getPrescriptionId())
                        .drCommonPrescriptionDetailVOS(detailVOS)
                        .build();
                voList.add(vo);
            }
        }
        return PageVO.newBuilder()
                .pageNo((int) page.getCurrent())
                .pageSize((int) page.getSize())
                .totalCount((int) page.getTotal())
                .result(voList).build();
    }

    /**
     * 新增常用方分组
     * @param doctorId
     * @param groupName
     */
    @Override
    public CommonPrescriptionGroup saveGroup(Long doctorId, String groupName) throws BusinessException {

        QueryWrapper<CommonPrescriptionGroup> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("doctor_id",doctorId);
        queryWrapper.eq("group_name",groupName);
        queryWrapper.eq("delete_flag",0);
        List<CommonPrescriptionGroup> commonPrescriptionGroups = commonPrescriptionGroupMapper.selectList(queryWrapper);
        if(CollectionUtils.isNotEmpty(commonPrescriptionGroups)){
            throw new BusinessException(-1,"该分组名已存在");
        }
        CommonPrescriptionGroup commonPrescriptionGroup = new CommonPrescriptionGroup();
        commonPrescriptionGroup.setChangedAt(new Date());
        commonPrescriptionGroup.setCreatedAt(new Date());
        commonPrescriptionGroup.setDeleteFlag(0);
        commonPrescriptionGroup.setGroupName(groupName);
        commonPrescriptionGroup.setDoctorId(doctorId);
        //获取医生用户中心Id
        BusinessUserIdDTO businessUserIdDTO = new BusinessUserIdDTO();
        businessUserIdDTO.setDoctorId(doctorId);
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(businessUserIdDTO);
        commonPrescriptionGroup.setUcDoctorId(ucUserIdVOResult.getData().getUcDoctorId());
        commonPrescriptionGroupMapper.insert(commonPrescriptionGroup);
        return commonPrescriptionGroup;
    }

    @Override
    public List<CommonPrescriptionGroup> groupNameList(Long doctorId) {
        QueryWrapper<CommonPrescriptionGroup> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("doctor_id",doctorId);
        queryWrapper.eq("delete_flag",0);
        queryWrapper.orderByDesc("created_at");
        return commonPrescriptionGroupMapper.selectList(queryWrapper);
    }

    @Override
    public List<HotRecomInfoVO> groupList(Long doctorId, int page, int num, int offset, String keyword) {
        List<DrCommonPrescription> dcpList = this.drCommonPrescriptionMapper.getDr(doctorId, keyword);
        List<HotRecomInfoVO> commonPrescriptionVOList = new ArrayList<>();

        if (!dcpList.isEmpty()) {
            List<HotRecomSkuVO> skus = null;

            for (DrCommonPrescription dcp : dcpList) {
                // 创建医生常用处方VO
                HotRecomInfoVO hotRecomInfoVO = new HotRecomInfoVO();

                Long id = dcp.getId();
                List<DrCommonPrescriptionDetail> detailList = this.drCommonPrescriptionDao.getCommonPrescriptionDetailList(id);
                if (!detailList.isEmpty()) {// 常用处方详情VO赋值
                    skus = new ArrayList<>();
                    for (DrCommonPrescriptionDetail detail : detailList) {

                        HotRecomSkuVO skuVO = new HotRecomSkuVO();
                        skuVO.setName(detail.getName());
                        skuVO.setQuantity(detail.getQuantity());
                        skuVO.setSkuId(detail.getSkuId());


                        skus.add(skuVO);
                    }
                    hotRecomInfoVO.setSkus(skus);
                }

                hotRecomInfoVO.setId(id);
                hotRecomInfoVO.setName(dcp.getName());
                hotRecomInfoVO.setSkuNum(detailList.size());
                hotRecomInfoVO.setGroupName(dcp.getGroupName());
                hotRecomInfoVO.setChangedAt(dcp.getChangedAt());

                // 设置诊断
                String diagnosis = dcp.getDiagnosis();
                if (StringUtils.isNotBlank(diagnosis)) {
                    hotRecomInfoVO.setDiagnosis(JSON.parseArray(diagnosis, String.class));
                }

                commonPrescriptionVOList.add(hotRecomInfoVO);
            }
        }
        //调整数据分组格式
        List<HotRecomInfoVO> voList = new ArrayList<>();
        //空数据直接返回
        if(CollectionUtils.isEmpty(commonPrescriptionVOList)){
            return voList;
        }
        Map<String, List<HotRecomInfoVO>> collect =
                commonPrescriptionVOList.stream().collect(Collectors.groupingBy(HotRecomInfoVO::getGroupName, Collectors.toList()));
        for (String groupName : collect.keySet()) {
            HotRecomInfoVO vo = new HotRecomInfoVO();
            vo.setGroupName(groupName);
            List<HotRecomInfoVO> subVOList = new ArrayList<>();
            List<HotRecomInfoVO> hotRecomInfoVOList = collect.get(groupName);
            //获取最大日期
            List<Date> dateList = hotRecomInfoVOList.stream().map(HotRecomInfoVO::getChangedAt).collect(Collectors.toList());
            Date max = Collections.max(dateList);
            vo.setHotRecomInfoVOS(hotRecomInfoVOList);
            vo.setChangedAt(max);
            voList.add(vo);
        }
        voList=voList.stream().sorted(Comparator.comparing(HotRecomInfoVO::getChangedAt).reversed()).collect(Collectors.toList());
        return voList;
    }

    @Override
    public PageResult<com.drstrong.health.common.vo.recom.HotRecomInfoVO> westernCustomPrescription(WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<DrCommonPrescription> prescriptionPage =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(westernCustomPrescriptionQueryVO.getPage(), westernCustomPrescriptionQueryVO.getNum());
        IPage<DrCommonPrescription> dcpList = this.drCommonPrescriptionMapper.getWesternDr(westernCustomPrescriptionQueryVO, prescriptionPage);
        List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> commonPrescriptionVOList = new ArrayList<>();
        if (!dcpList.getRecords().isEmpty()) {
            List<com.drstrong.health.common.vo.recom.HotRecomSkuVO> skus = null;
            for (DrCommonPrescription dcp : dcpList.getRecords()) {
                // 创建医生常用处方VO
                com.drstrong.health.common.vo.recom.HotRecomInfoVO hotRecomInfoVO = new com.drstrong.health.common.vo.recom.HotRecomInfoVO();
                Long id = dcp.getId();
                List<DrCommonPrescriptionDetail> detailList = this.drCommonPrescriptionDao.getCommonPrescriptionDetailList(id);
                if (!detailList.isEmpty()) {// 常用处方详情VO赋值
                    skus = new ArrayList<>();
                    for (DrCommonPrescriptionDetail detail : detailList) {
                        com.drstrong.health.common.vo.recom.HotRecomSkuVO skuVO = new com.drstrong.health.common.vo.recom.HotRecomSkuVO();
                        skuVO.setName(detail.getName());
                        skuVO.setQuantity(detail.getQuantity());
                        skuVO.setSkuId(detail.getSkuId());
                        skus.add(skuVO);
                    }
                    hotRecomInfoVO.setSkus(skus);
                }
                hotRecomInfoVO.setId(id);
                hotRecomInfoVO.setName(dcp.getName());
                hotRecomInfoVO.setSkuNum(detailList.size());
                hotRecomInfoVO.setGroupName(dcp.getGroupName());
                hotRecomInfoVO.setCreatedAt(dcp.getCreatedAt());
                hotRecomInfoVO.setChangedAt(dcp.getChangedAt());
                // 设置诊断
                String diagnosis = dcp.getDiagnosis();
                if (StringUtils.isNotBlank(diagnosis)) {
                    hotRecomInfoVO.setDiagnosis(JSON.parseArray(diagnosis, String.class));
                }
                commonPrescriptionVOList.add(hotRecomInfoVO);
            }
        }
        //获取所有skuId去查询政策标签
        Set<Long> allSkuIds = new HashSet<>();
        commonPrescriptionVOList.forEach(hotRecomInfoVO -> {
            Set<Long> skuIds = hotRecomInfoVO.getSkus().stream()
                    .map(com.drstrong.health.common.vo.recom.HotRecomSkuVO::getSkuId)
                    .collect(Collectors.toSet());
            allSkuIds.addAll(skuIds);
        });
        Map<Long, List<SkuLabelInfoVO>> skuLabelInfoMap = productFeignPlus.getSkuLabelInfo(allSkuIds, false, AgencyConstant.HAINAN_AGENCY.longValue());
        commonPrescriptionVOList.forEach(hotRecomInfoVO -> {
            hotRecomInfoVO.getSkus().forEach(skuVO -> {
                List<SkuLabelInfoVO> skuLabelInfoVOS = skuLabelInfoMap.get(skuVO.getSkuId());
                List<com.drstrong.health.common.vo.prescription.SkuLabelInfoVO> skuLabelInfoVO = cn.hutool.core.bean.BeanUtil.copyToList(skuLabelInfoVOS, com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class);
                skuVO.setSkuLabelInfoVOList(CollUtil.isEmpty(skuLabelInfoVO) ? Lists.newArrayList() : skuLabelInfoVO);
            });
        });
        //调整数据分组格式
        List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> voList = new ArrayList<>();
        //空数据直接返回
        if(CollectionUtils.isEmpty(commonPrescriptionVOList)){
            return new PageResult<>(Lists.newArrayList(),0,westernCustomPrescriptionQueryVO.getNum(),westernCustomPrescriptionQueryVO.getPage());
        }
        Map<String, List<com.drstrong.health.common.vo.recom.HotRecomInfoVO>> collect =
                commonPrescriptionVOList.stream().collect(Collectors.groupingBy(com.drstrong.health.common.vo.recom.HotRecomInfoVO::getGroupName, Collectors.toList()));
        for (String groupName : collect.keySet()) {
            com.drstrong.health.common.vo.recom.HotRecomInfoVO vo = new com.drstrong.health.common.vo.recom.HotRecomInfoVO();
            vo.setGroupName(groupName);
            List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> hotRecomInfoVOList = collect.get(groupName);
            //获取最大日期
            List<Date> dateList = hotRecomInfoVOList.stream().map(com.drstrong.health.common.vo.recom.HotRecomInfoVO::getChangedAt).collect(Collectors.toList());
            Date max = Collections.max(dateList);
            vo.setHotRecomInfoVOS(hotRecomInfoVOList);
            vo.setChangedAt(max);
            voList.add(vo);
        }
        voList=voList.stream().sorted(Comparator.comparing(com.drstrong.health.common.vo.recom.HotRecomInfoVO::getChangedAt).reversed()).collect(Collectors.toList());
        List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> all = new ArrayList<>();
        for (com.drstrong.health.common.vo.recom.HotRecomInfoVO hotRecomInfoVO : voList) {
            all.addAll(hotRecomInfoVO.getHotRecomInfoVOS());
        }
        return new PageResult<>(all,(int) dcpList.getTotal(),westernCustomPrescriptionQueryVO.getNum(),westernCustomPrescriptionQueryVO.getPage());
    }


    @Override
    public List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> westernCustomPrescriptionV2(WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO) {
        List<DrCommonPrescription> dcpList = this.drCommonPrescriptionMapper.getWesternDr(westernCustomPrescriptionQueryVO);
        List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> commonPrescriptionVOList = new ArrayList<>();
        if (!dcpList.isEmpty()) {
            List<com.drstrong.health.common.vo.recom.HotRecomSkuVO> skus = null;
            for (DrCommonPrescription dcp : dcpList) {
                // 创建医生常用处方VO
                com.drstrong.health.common.vo.recom.HotRecomInfoVO hotRecomInfoVO = new com.drstrong.health.common.vo.recom.HotRecomInfoVO();
                Long id = dcp.getId();
                List<DrCommonPrescriptionDetail> detailList = this.drCommonPrescriptionDao.getCommonPrescriptionDetailList(id);
                if (!detailList.isEmpty()) {// 常用处方详情VO赋值
                    skus = new ArrayList<>();
                    for (DrCommonPrescriptionDetail detail : detailList) {
                        com.drstrong.health.common.vo.recom.HotRecomSkuVO skuVO = new com.drstrong.health.common.vo.recom.HotRecomSkuVO();
                        skuVO.setName(detail.getName());
                        skuVO.setQuantity(detail.getQuantity());
                        skuVO.setSkuId(detail.getSkuId());
                        skus.add(skuVO);
                    }
                    hotRecomInfoVO.setSkus(skus);
                }
                hotRecomInfoVO.setId(id);
                hotRecomInfoVO.setName(dcp.getName());
                hotRecomInfoVO.setSkuNum(detailList.size());
                hotRecomInfoVO.setGroupName(dcp.getGroupName());
                hotRecomInfoVO.setCreatedAt(dcp.getCreatedAt());
                hotRecomInfoVO.setChangedAt(dcp.getChangedAt());
                // 设置诊断
                String diagnosis = dcp.getDiagnosis();
                if (StringUtils.isNotBlank(diagnosis)) {
                    hotRecomInfoVO.setDiagnosis(JSON.parseArray(diagnosis, String.class));
                }
                commonPrescriptionVOList.add(hotRecomInfoVO);
            }
        }
        //获取所有skuId去查询政策标签
        Set<Long> allSkuIds = new HashSet<>();
        commonPrescriptionVOList.forEach(hotRecomInfoVO -> {
            Set<Long> skuIds = hotRecomInfoVO.getSkus().stream()
                    .map(com.drstrong.health.common.vo.recom.HotRecomSkuVO::getSkuId)
                    .collect(Collectors.toSet());
            allSkuIds.addAll(skuIds);
        });
        Map<Long, List<SkuLabelInfoVO>> skuLabelInfoMap = productFeignPlus.getSkuLabelInfo(allSkuIds, false, AgencyConstant.HAINAN_AGENCY.longValue());
        commonPrescriptionVOList.forEach(hotRecomInfoVO -> {
            hotRecomInfoVO.getSkus().forEach(skuVO -> {
                List<SkuLabelInfoVO> skuLabelInfoVOS = skuLabelInfoMap.get(skuVO.getSkuId());
                List<com.drstrong.health.common.vo.prescription.SkuLabelInfoVO> skuLabelInfoVO = cn.hutool.core.bean.BeanUtil.copyToList(skuLabelInfoVOS, com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class);
                skuVO.setSkuLabelInfoVOList(CollUtil.isEmpty(skuLabelInfoVO) ? Lists.newArrayList() : skuLabelInfoVO);
            });
        });
        //调整数据分组格式
        List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> voList = new ArrayList<>();
        //空数据直接返回
        if(CollectionUtils.isEmpty(commonPrescriptionVOList)){
            return Lists.newArrayList();
        }
        Map<String, List<com.drstrong.health.common.vo.recom.HotRecomInfoVO>> collect =
                commonPrescriptionVOList.stream().collect(Collectors.groupingBy(com.drstrong.health.common.vo.recom.HotRecomInfoVO::getGroupName, Collectors.toList()));
        for (String groupName : collect.keySet()) {
            com.drstrong.health.common.vo.recom.HotRecomInfoVO vo = new com.drstrong.health.common.vo.recom.HotRecomInfoVO();
            vo.setGroupName(groupName);
            List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> hotRecomInfoVOList = collect.get(groupName);
            //获取最大日期
            List<Date> dateList = hotRecomInfoVOList.stream().map(com.drstrong.health.common.vo.recom.HotRecomInfoVO::getChangedAt).collect(Collectors.toList());
            Date max = Collections.max(dateList);
            vo.setHotRecomInfoVOS(hotRecomInfoVOList);
            vo.setChangedAt(max);
            voList.add(vo);
        }
        voList=voList.stream().sorted(Comparator.comparing(com.drstrong.health.common.vo.recom.HotRecomInfoVO::getChangedAt).reversed()).collect(Collectors.toList());
        List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> all = new ArrayList<>();
        for (com.drstrong.health.common.vo.recom.HotRecomInfoVO hotRecomInfoVO : voList) {
            all.addAll(hotRecomInfoVO.getHotRecomInfoVOS());
        }
        return all;
    }
}
