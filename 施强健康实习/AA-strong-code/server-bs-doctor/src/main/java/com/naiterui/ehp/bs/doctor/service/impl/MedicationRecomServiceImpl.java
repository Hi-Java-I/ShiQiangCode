package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.product.enums.DictTypeEnum;
import com.drstrong.health.product.model.dto.DictDTO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.domain.MedicineUsage;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.MedicineUsageMapper;
import com.naiterui.ehp.bs.doctor.remote.pro.ProductRemoteService;
import com.naiterui.ehp.bs.doctor.service.IMedicationRecomSerivce;
import com.naiterui.ehp.bs.doctor.utils.VersionUtil;
import com.naiterui.ehp.bs.doctor.vo.GloableConfigVo;
import com.naiterui.ehp.bs.doctor.vo.medicine.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 用药推荐
 */
@Service
public class MedicationRecomServiceImpl implements IMedicationRecomSerivce {

    private static final Logger LOGGER = LoggerFactory.getLogger(MedicationRecomServiceImpl.class);

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private MedicineUsageMapper medicineUsageMapper;

    @Resource
    private ProductRemoteService productRemoteService;

    @Value("${is.have.new.usage:3.17.1}")
    private String isHaveNewUsage;

    /**
     * 获取指定日期范围内的推荐记录
     * @param recomStatus 推荐购药状态
     * @param start 开始日期
     * @param end 结束日期
     * @return
     */
    @Override
    public List<MedicationRecomBO> getSpecifydayRecom(Integer recomStatus, Date start, Date end) {
        String startStr = DateUtil.formatDate(start, DateUtil.DATE_TIME_FORMAT);
        String endStr = DateUtil.formatDate(end, DateUtil.DATE_TIME_FORMAT);
        return this.recomFeginClient.getSpecifydayRecom(recomStatus, startStr, endStr);
    }

    @Override
    public Map<Long, List<MedicationRecomDetailBO>> getRecomDetails(Set<Long> recomIdSet) {
        String recomIdStr = recomIdSet.stream().map(id -> id + "").collect(Collectors.joining(","));
        List<MedicationRecomDetailBO> detailBOList = this.recomFeginClient.getRecomDetails(recomIdStr);
        return detailBOList.stream().collect(Collectors.groupingBy(MedicationRecomDetailBO::getRecommendId));
    }

    @Override
    public GloableConfigVo getUsage(Long doctorId, Integer type) {
        //获取系统配置的属性
        QueryWrapper<MedicineUsage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("global_flag", 1);
        queryWrapper.eq("delete_flag", 0);
        if (type != 0 && (type == 3 || type == 5)) {
            queryWrapper.eq("usage_type", type);
        }
        List<MedicineUsage> medicineUsages = medicineUsageMapper.selectList(queryWrapper);
        List<DictDTO> dictDTOList = Lists.newArrayList();
        if (Lists.newArrayList(0, 1, 2, 4).contains(type)) {
            dictDTOList.addAll(productRemoteService.getMedicineUsageInfo(type));
        }

        //获取医生个人配置
        QueryWrapper<MedicineUsage> personQueryWrapper = new QueryWrapper<>();
        personQueryWrapper.eq("global_flag", 2);
        personQueryWrapper.eq("doctor_id", doctorId);
        personQueryWrapper.eq("delete_flag", 0);
        if (type != 0) {
            personQueryWrapper.eq("usage_type", type);
        }
        personQueryWrapper.orderByAsc("created_at");
        List<MedicineUsage> personMedicineUsages = medicineUsageMapper.selectList(personQueryWrapper);
        //组装数据
        GloableConfigVo gloableConfigVo = new GloableConfigVo();

        //服用时间
        List<String> medicineTakeDateList = new ArrayList<>();
        //服用方式
        List<String> medicineTakeMethodList = new ArrayList<>();
        //用量
        List<MedicineDosageVO> medicineDosageList = new ArrayList<>();
        //单位
        List<String> medicineUnitList = new ArrayList<>();
        //服药周期
        List<MedicineCycleVO> medicineCycleList = new ArrayList<>();
        //数据处理包装
        handleData(type, medicineUsages, dictDTOList, medicineTakeDateList, medicineTakeMethodList, medicineDosageList, medicineUnitList, medicineCycleList);
        //叠加个人配置
        handleData(personMedicineUsages, medicineTakeDateList, medicineTakeMethodList, medicineDosageList, medicineUnitList, medicineCycleList);
        //设置服用时间
        gloableConfigVo.setMedicineTakeDateList(medicineTakeDateList);
        //设置服用方式
        gloableConfigVo.setMedicineTakeMethodList(medicineTakeMethodList);
        //设置用量
        gloableConfigVo.setMedicineDosageList(medicineDosageList);
        //设置单位
        gloableConfigVo.setMedicineUnitList(medicineUnitList);
        //设置服药周期
        gloableConfigVo.setMedicineCycleList(medicineCycleList);

        if (type == 0) {
            gloableConfigVo.setMedicineDateUnitList(MedicineDateUnitVO.toVOList());
            gloableConfigVo.setMedicineCustomDataUnitList(MedicineCustomDataUnitVO.toVOList());
            gloableConfigVo.setMedicineDateAndMethodList(MedicineDateAndMethodVO.toVOList());
            gloableConfigVo.setMedicineCycleDateUnitList(MedicineCycleUnitVO.toVOList());
            gloableConfigVo.setMedicineCustomCycleUnitList(MedicineCustomCycleUnitVO.toVOList());
        }
        // TODO 张子彦 版本号兼容
        if ((Objects.equals(type, 3) || Objects.equals(type, 0)) && !checkIsHaveNewUsage()) {
            gloableConfigVo.setMedicineDosageList(
                    Optional.ofNullable(gloableConfigVo.getMedicineDosageList()).orElse(new ArrayList<>()).stream().filter(i -> !Objects.equals(i.getFrequency(), 0)).collect(Collectors.toList())
            );
        }
        return gloableConfigVo;
    }


    private boolean checkIsHaveNewUsage() {
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        LOGGER.info("当前版本号：{}", version);
        if (VersionUtil.compareVersion(isHaveNewUsage, version) <= 0) {
            return true;
        }
        return false;
    }

    /**
     * 数据格式处理
     * @param medicineUsages
     * @param medicineTakeDateList
     * @param medicineTakeMethodList
     * @param medicineDosageList
     * @param medicineUnitList
     * @param medicineCycleList
     */
    private void handleData(Integer type, List<MedicineUsage> medicineUsages, List<DictDTO> dictDTOList, List<String> medicineTakeDateList, List<String> medicineTakeMethodList,
                            List<MedicineDosageVO> medicineDosageList, List<String> medicineUnitList, List<MedicineCycleVO> medicineCycleList) {
        if (CollectionUtil.isNotEmpty(dictDTOList)) {
            Map<String, List<DictDTO>> dictTypeAndDictDTOListMap = dictDTOList.stream().collect(Collectors.groupingBy(DictDTO::getDictType));
            if (type == 1 || type == 0) {
                List<DictDTO> dictDTOS = dictTypeAndDictDTOListMap.get(DictTypeEnum.USAGE_TIMES_DICT.getCode());
                if (CollectionUtil.isNotEmpty(dictDTOS)) {
                    for (DictDTO dictDTO : dictDTOS) {
                        medicineTakeDateList.add(dictDTO.getDictValue());
                    }
                }
            }
            if (type == 2 || type == 0) {
                List<DictDTO> dictDTOS = dictTypeAndDictDTOListMap.get(DictTypeEnum.USAGE_METHODS_DICT.getCode());
                if (CollectionUtil.isNotEmpty(dictDTOS)) {
                    for (DictDTO dictDTO : dictDTOS) {
                        medicineTakeMethodList.add(dictDTO.getDictValue());
                    }
                }
            }
            if (type == 4 || type == 0) {
                List<DictDTO> dictDTOS = dictTypeAndDictDTOListMap.get(DictTypeEnum.DOSE_UNITS_DICT.getCode());
                if (CollectionUtil.isNotEmpty(dictDTOS)) {
                    for (DictDTO dictDTO : dictDTOS) {
                        medicineUnitList.add(dictDTO.getDictValue());
                    }
                }
            }
        }

        for (MedicineUsage medicineUsage : medicineUsages) {
            if (medicineUsage.getType() == 3 || medicineUsage.getType() == 0) {
                MedicineDosageVO medicineDosageVO = new MedicineDosageVO();
                medicineDosageVO.setDosageStr(medicineUsage.getFullName());
                medicineDosageVO.setDataUnit(medicineUsage.getDataunit());
                medicineDosageVO.setDateNumber(medicineUsage.getDatenumber());
                medicineDosageVO.setFrequency(medicineUsage.getFrequency());
                medicineDosageList.add(medicineDosageVO);
            }
            if (medicineUsage.getType() == 5 || medicineUsage.getType() == 0) {
                MedicineCycleVO medicineCycleVO = new MedicineCycleVO();
                medicineCycleVO.setCycleStr(medicineUsage.getFullName());
                medicineCycleVO.setDateNumber(medicineUsage.getDatenumber());
                medicineCycleVO.setCycleDateUnit(medicineUsage.getDataunit());
                medicineCycleList.add(medicineCycleVO);
            }
        }
    }

    private void handleData(List<MedicineUsage> medicineUsages, List<String> medicineTakeDateList, List<String> medicineTakeMethodList,
                            List<MedicineDosageVO> medicineDosageList, List<String> medicineUnitList, List<MedicineCycleVO> medicineCycleList) {
        for (MedicineUsage medicineUsage : medicineUsages) {
            if (medicineUsage.getType() == 1 || medicineUsage.getType() == 0) {
                medicineTakeDateList.add(medicineUsage.getFullName());
            }
            if (medicineUsage.getType() == 2 || medicineUsage.getType() == 0) {
                medicineTakeMethodList.add(medicineUsage.getFullName());
            }
            if (medicineUsage.getType() == 3 || medicineUsage.getType() == 0) {
                MedicineDosageVO medicineDosageVO = new MedicineDosageVO();
                medicineDosageVO.setDosageStr(medicineUsage.getFullName());
                medicineDosageVO.setDataUnit(medicineUsage.getDataunit());
                medicineDosageVO.setDateNumber(medicineUsage.getDatenumber());
                medicineDosageVO.setFrequency(medicineUsage.getFrequency());
                medicineDosageList.add(medicineDosageVO);
            }
            if (medicineUsage.getType() == 4 || medicineUsage.getType() == 0) {
                medicineUnitList.add(medicineUsage.getFullName());
            }
            if (medicineUsage.getType() == 5 || medicineUsage.getType() == 0) {
                MedicineCycleVO medicineCycleVO = new MedicineCycleVO();
                medicineCycleVO.setCycleStr(medicineUsage.getFullName());
                medicineCycleVO.setDateNumber(medicineUsage.getDatenumber());
                medicineCycleVO.setCycleDateUnit(medicineUsage.getDataunit());
                medicineCycleList.add(medicineCycleVO);
            }
        }
    }

    /**
     *  2.21版本 新增自定义用法用量相关
     * @param doctorId
     * @param type
     * @param medicineDosage
     * @param name
     * @return
     */
    @Override
    public GloableConfigVo addUsage(Long doctorId, Integer type, String medicineDosage, String name) throws BusinessException {
        MedicineUsage medicineUsage = new MedicineUsage();
        medicineUsage.setDoctorId(doctorId);
        //获取用户中心id
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        medicineUsage.setUcDoctorId(doctor.getUcUserId());
        medicineUsage.setType(type);
        medicineUsage.setDeleteFlag(0);
        medicineUsage.setCreatedAt(new Date());
        medicineUsage.setChangedAt(new Date());
        medicineUsage.setCreatedBy(doctorId);
        medicineUsage.setChangedBy(doctorId);
        medicineUsage.setFullName(name);
        medicineUsage.setGlobalFlag(2);
        //用量的话特殊处理
        if (type == 3) {
            String[] split = medicineDosage.split("-");
            List<String> strings = Arrays.asList(split);
            //拼接全称每日一次
            StringBuffer joiner = new StringBuffer("每");
            int flag = 1;
            //去除第一个1数字
            for (String string : strings) {
                if (flag == 1) {
                    if ("1".equals(string)) {
                        continue;
                    }
                }
                joiner.append(string);
                flag++;
            }
            joiner.append("次");
            //设置用量全拼和 频率
            medicineUsage.setFullName(joiner.toString());
            medicineUsage.setDatenumber(Integer.valueOf(split[0]));
            medicineUsage.setDataunit(split[1]);
            medicineUsage.setFrequency(Integer.valueOf(split[2]));
            //用药周期也特殊处理
        } else if (type == 5) {
            //周期有月的话特殊处理,增加一个字个
            if (name.contains("月")) {
                //字符第一次出现的位置
                StringBuilder stringBuilder = new StringBuilder(name);
                int index = stringBuilder.indexOf("月");
                stringBuilder.insert(index, "个");
                medicineUsage.setFullName(stringBuilder.toString());
            }
            name = name.replace("个", "");
            medicineUsage.setDatenumber(Integer.valueOf(name.substring(0, name.length() - 1)));
            medicineUsage.setDataunit(name.substring(name.length() - 1));
        }
        //查找是否已存在
        QueryWrapper<MedicineUsage> medicineUsageQueryWrapper = new QueryWrapper<>();
        medicineUsageQueryWrapper.eq("usage_type", type);
        medicineUsageQueryWrapper.eq("delete_flag", 0);
        medicineUsageQueryWrapper.eq("full_name", medicineUsage.getFullName());
        medicineUsageQueryWrapper.eq("global_flag", 1);
        List<MedicineUsage> medicineUsages = medicineUsageMapper.selectList(medicineUsageQueryWrapper);
        QueryWrapper<MedicineUsage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("usage_type", type);
        queryWrapper.eq("delete_flag", 0);
        queryWrapper.eq("full_name", medicineUsage.getFullName());
        queryWrapper.eq("global_flag", 2);
        queryWrapper.eq("doctor_id", doctorId);
        List<MedicineUsage> medicineUsageList = medicineUsageMapper.selectList(queryWrapper);

        if (!CollectionUtils.isEmpty(medicineUsages) || !CollectionUtils.isEmpty(medicineUsageList)) {
            throw new BusinessException(-1, "已存在该标签");
        }
        medicineUsageMapper.insert(medicineUsage);
        GloableConfigVo usage = this.getUsage(doctorId, type);
        return usage;
    }

    @Override
    public GloableConfigVo getUsageInfo() {
        //设置常量
        GloableConfigVo gloableConfigVo = new GloableConfigVo();
        gloableConfigVo.setMedicineDateUnitList(MedicineDateUnitVO.toVOList());
        gloableConfigVo.setMedicineCustomDataUnitList(MedicineCustomDataUnitVO.toVOList());
        gloableConfigVo.setMedicineDateAndMethodList(MedicineDateAndMethodVO.toVOList());
        gloableConfigVo.setMedicineCycleDateUnitList(MedicineCycleUnitVO.toVOList());
        gloableConfigVo.setMedicineCustomCycleUnitList(MedicineCustomCycleUnitVO.toVOList());
        return gloableConfigVo;
    }
}
