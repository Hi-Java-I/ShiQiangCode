package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.domain.MedicationBox;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.IDoctorRecordRelationDao;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.mapper.MedicationBoxMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.DoctorFacadePlus;
import com.naiterui.ehp.bs.doctor.remote.pro.ProductRemoteService;
import com.naiterui.ehp.bs.doctor.service.IMedicationBoxService;
import com.naiterui.ehp.bs.doctor.vo.HabitualMedicationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2024/10/28 15:58
 * @ClassName: MedicationBoxServiceImpl
 * @Description : TODO 请用一句话描述该类的功能
 */
@Service
@Slf4j
public class MedicationBoxServiceImpl extends ServiceImpl<MedicationBoxMapper, MedicationBox> implements IMedicationBoxService {

    @Resource
    private IDoctorRecordRelationDao doctorRecordRelationDao;

    @Resource
    private ProductRemoteService productRemoteService;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    /**
     * 根据医生ID获取该医生的习惯用药（包括常用药/健康用品/协定方）
     * 提供给聚合查询的内部接口（也充当了原先习惯用药那边的查询）
     *
     * @param ucUserId
     * @param skuType 但是有一个点，5也算是1的一种，5是中成药(里面的数据既有1和5，防止可能会用到查询，所以在修复数据的时候没有统一改为1，仍还是有1和5的存在)，也是中药的一种，所以传1的话，会将1和5的数据反给你
     * @param key
     * @see com.drstrong.health.common.enums.AirPharmacyMedicineTypeEnum
     * @return
     */
    @Override
    public HabitualMedicationVO getMedicationBoxList(Long ucUserId, Integer skuType, String key, int currPage, int pageSize) {
        DoctorVO doctorVO = doctorFacadePlus.selectDoctorByUcUserId(ucUserId);
        Long doctorId = doctorVO.getId();
        HabitualMedicationVO habitualMedicationVO = new HabitualMedicationVO(
                0,
                new PageResult<>(Lists.newArrayList(), 0, pageSize, currPage),
                new PageResult<>(Lists.newArrayList(), 0, pageSize, currPage),
                new PageResult<>(Lists.newArrayList(), 0, pageSize, currPage)
        );
        if (ObjectUtil.isEmpty(doctorId) || ObjectUtil.isEmpty(skuType)) {
            // 防止不传导致的全表扫描
            return habitualMedicationVO;
        }
        habitualMedicationVO.setMedicineType(skuType);
        log.info("根据医生ID获取该医生的习惯用药getMedicationBoxList, doctorId={}, skuType={}, key:{}", doctorId, skuType, key);
        Integer agencyId = getAgencyId(doctorId, null);
        LambdaQueryWrapper<MedicationBox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MedicationBox::getDoctorId, doctorId);
        // 部分魔法值使用 ProductTypeEnum 枚举（中成药 5）
        if (Objects.equals(skuType, AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue()) || Objects.equals(skuType, ProductTypeEnum.CHINESE_PATENT.getCode())) {
            // 查1和5类型的中药
            wrapper.in(MedicationBox::getMedicineType, AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue(), ProductTypeEnum.CHINESE_PATENT.getCode());
        } else if (Objects.equals(skuType, AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            // 如果是协定方，那么就是 eq 7
            wrapper.eq(MedicationBox::getMedicineType, AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        } else {
            // 其他情况就直接 eq 就可以了（反正没有数据，也走不下去）
            wrapper.eq(MedicationBox::getMedicineType, skuType);
        }
        Page<MedicationBox> page = new Page<>(currPage, pageSize);
        wrapper.orderByDesc(MedicationBox::getCreatedAt);
        Page<MedicationBox> boxPage = this.page(page, wrapper);
        if (ObjectUtil.isNull(boxPage) || CollectionUtil.isEmpty(boxPage.getRecords())) {
            return habitualMedicationVO;
        }
        log.info("根据对应的药品类型查询出来的药品List:{}", boxPage.getRecords());
        // 现在都用skuCode来进行查询
        List<String> skuCodeList = boxPage.getRecords().stream().map(MedicationBox::getMedicineCode).collect(Collectors.toList());
        // 根据商品Code列表查询商品信息
        if (Objects.equals(skuType, AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue())
                || Objects.equals(skuType, AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue())
                || Objects.equals(skuType, ProductTypeEnum.CHINESE_PATENT.getCode())) {
            List<ProductListInfoVO> productListInfoVOS = productRemoteService.getFrequentlyUsedProductListBySkuCode(skuCodeList, agencyId, key);
            List<ProductListInfoVO> sortedProductListInfoVOS = extractedSortVOList(
                    productListInfoVOS,
                    skuCodeList,
                    ProductListInfoVO::getSkuCode
            );
            PageResult<ProductListInfoVO> pageVO = extractedPageResult(currPage, pageSize, sortedProductListInfoVOS.size(), sortedProductListInfoVOS);
            if (AirPharmacyMedicineTypeEnum.CHINESE_AND_WESTERN_MEDICINE.getValue().equals(skuType) || Objects.equals(skuType, ProductTypeEnum.CHINESE_PATENT.getCode())) {
                habitualMedicationVO.setWesternMedicineList(pageVO);
            } else if (AirPharmacyMedicineTypeEnum.HEALTH_MEDICINE.getValue().equals(skuType)) {
                habitualMedicationVO.setHealthMedicineList(pageVO);
            }
        } else if (Objects.equals(skuType, AirPharmacyMedicineTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            // 调用远程接口，获取协定方的信息（传code、key）
            List<ProtocolPrescriptionVO> protocolPrescriptionVOS = recomFeignPlus.queryAgreementForHabitualMedication(ucUserId, skuCodeList, agencyId, key);
            List<ProtocolPrescriptionVO> sortedProductListInfoVOS = extractedSortVOList(
                    protocolPrescriptionVOS,
                    skuCodeList,
                    ProtocolPrescriptionVO::getPrescriptionSn
            );
            PageResult<ProtocolPrescriptionVO> pageVO = extractedPageResult(currPage, pageSize, sortedProductListInfoVOS.size(), sortedProductListInfoVOS);
            habitualMedicationVO.setProtocolPrescriptionList(pageVO);
        }
        // 其他情况，那就不考虑了，如果说走到了这一步，那就直接返回即可
        return habitualMedicationVO;


    }

    private <T> PageResult<T> extractedPageResult(int currPage, int pageSize, int totalCount, List<T> list) {
        return new PageResult<>(list, totalCount, pageSize, currPage);
    }

    private <T> List<T> extractedSortVOList(List<T> list, List<String> skuCodeList, Function<T, String> skuCodeExtractor) {
        // 将列表转为 Map，方便按 skuCodeList 的顺序重新映射
        Map<String, T> productMap = list.stream()
                .collect(Collectors.toMap(skuCodeExtractor, Function.identity(), (a, b) -> a));
        // 按 skuCodeList 的顺序重新组装列表
        return skuCodeList.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 获取对应的互联网医院
     *
     * @param doctorId
     * @param patientId
     * @return
     * @throws BusinessException
     */
    private Integer getAgencyId(Long doctorId, Long patientId) throws BusinessException {
        // 2022.5.30后，按医生所在的互联网医院筛选药品相关的数据
        if (doctorId != null) {
            //取医生互联网医院
            DrRecordRelation recordRelationByDoctorId = doctorRecordRelationDao.getRecordRelationByDoctorId(doctorId);
            if (recordRelationByDoctorId != null) {
                return recordRelationByDoctorId.getAgencyId();
            }
        }
        //默认互联网医院
        return AgencyContant.TONGLU_AGENCY;
    }

    /**
     * 通过医生Id查找对应的习惯用药信息(不传doctorId就是所有医生的习惯用药信息)
     * @param doctorIdList
     * @return
     */
    @Override
    public List<MedicationBox> getMedicationBoxByDr(List<Long> doctorIdList) {
        LambdaQueryWrapper<MedicationBox> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CollectionUtil.isNotEmpty(doctorIdList), MedicationBox::getDoctorId, doctorIdList);
        return this.list(wrapper);
    }

    @Override
    public MedicationBox getMedicationBoxByDrSkuCode(Long doctorId, String skuCode) {
        if (Objects.isNull(doctorId) || Objects.isNull(skuCode)) {
            return null;
        }
        LambdaQueryWrapper<MedicationBox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MedicationBox::getDoctorId, doctorId);
        wrapper.eq(MedicationBox::getMedicineCode, skuCode);
        wrapper.orderByDesc(MedicationBox::getChangedAt);
        List<MedicationBox> list = this.list(wrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public Map<String, Boolean> getMedicationBoxByDoctor(Long doctorId) {
        if (Objects.isNull(doctorId)) {
            return Maps.newHashMap();
        }
        LambdaQueryWrapper<MedicationBox> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MedicationBox::getDoctorId, doctorId)
                .eq(MedicationBox::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        List<MedicationBox> list = this.list(wrapper);
        // 以药品编码为 key，value 为 true
        if (CollectionUtil.isNotEmpty(list)) {
            return list.stream().collect(Collectors.toMap(MedicationBox::getMedicineCode, v -> Boolean.TRUE, (v1, v2) -> v1));
        }
        return Maps.newHashMap();
    }
}
