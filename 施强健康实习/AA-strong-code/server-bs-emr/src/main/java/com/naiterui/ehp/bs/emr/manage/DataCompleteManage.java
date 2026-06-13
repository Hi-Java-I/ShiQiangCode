package com.naiterui.ehp.bs.emr.manage;

import cn.hutool.core.collection.CollectionUtil;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import com.drstrong.health.assistant.model.dto.DataCompleteDTO;
import com.drstrong.health.common.exception.BusinessException;

import com.drstrong.health.common.utils.UserUtil;

import com.naiterui.ehp.bs.emr.dao.mongo.DataCompleteLogDao;
import com.naiterui.ehp.bs.emr.entity.mongo.DataCompleteLog;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mysql.Checklist;
import com.naiterui.ehp.bs.emr.entity.mysql.DaDoctorAssistant;
import com.naiterui.ehp.bs.emr.entity.mysql.LifeStyleRecord;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrHealthInfo;

import com.naiterui.ehp.bs.emr.mapper.LifeStyleRecordMapper;
import com.naiterui.ehp.bs.emr.mapper.PhrHealthInfoMapper;
import com.naiterui.ehp.bs.emr.service.IDaDoctorAssistantService;

import com.naiterui.ehp.bs.emr.service.IPhrHealthInfoService;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OfflineCaseVO;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import com.drstrong.health.assistant.remote.api.work.DataCompleteRemoteApi;

/**
 * 【建管绩效】数据完善积分统计工具
 */
@Component
@Slf4j
public class DataCompleteManage {

    @Resource
    private PhrHealthInfoMapper phrHealthInfoMapper;

    @Resource
    private LifeStyleRecordMapper lifeStyleRecordMapper;

    @Resource
    private DataCompleteLogDao dataCompleteLogDao;

    @Resource
    private DataCompleteRemoteApi dataCompleteRemoteApi;

    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;
    /**
     * 基本信息-数据完善-需要统计-字段
     */
    @Value("#{'${dataComplete.fields.phrHealthInfo}'.split(',')}")
    private List<String> PHR_HEALTH_INFO_COUNT_FIELD;

    /**
     * 病史信息-数据完善-需要统计-字段
     */
    @Value("#{'${dataComplete.fields.historyCustomInfo}'.split(',')}")
    private List<String> HISTORY_CUSTOM_FIELD;

    /**
     * 生活方式-数据完善-需要统计-字段
     */
    @Value("#{'${dataComplete.fields.LifeStyleRecord}'.split(',')}")
    private List<String> LIFESTYLE_RECORD_FIELD;
    /**
     * 线下病历-数据完善-需要统计-字段
     */
    @Value("#{'${dataComplete.fields.offlineCase}'.split(',')}")
    private List<String> OFFLINE_CASE_FIELD;
    /**
     * 病史信息-数据完善-需要统计-默认值
     */
    @Value("#{${dataComplete.fields_default_map.historyCustomInfo}}")
    private Map<String,Object> HISTORY_CUSTOM_FIELD_DEFAULT_MAP;

    /**
     * 病史信息-数据完善-需要统计-的字段对应的自定义字段
     * 这里加这个是因为：病史信息相关字段落入库中的字段是两个
     * 比如： 家族病史 在库中是两个 字段 ， '家族病史'和'自定义家族病史' 但是数据完善度只算一个
     */
    @Value("#{${dataComplete.fields_customize_map.historyCustomInfo}}")
    private Map<String,String> HISTORY_CUSTOM_FIELD_CUSTOMIZE_MAP;

    /**
     * 基本信息-数据完善-需要统计-默认值
     */
    @Value("#{${dataComplete.fields_default_map.phrHealthInfo}}")
    private Map<String, Object> PHR_HEALTH_INFO_COUNT_FIELD_DEFAULT_MAP;

    /**
     * 生活方式-数据完善-需要统计-默认值
     */
    @Value("#{${dataComplete.fields_default_map.LifeStyleRecord}}")
    private Map<String, Object> LIFE_STYLE_RECORD_DEFAULT_MAP;


    /**
     * 生活方式-数据完善-需要统计-默认值
     */
    @Value("#{${dataComplete.fields_default_map.offlineCaseComplete}}")
    private Map<String, Object> LOFFLINE_CASE_COMPLETE_DEFAULT_MAP;

    /**
     * 患者基本信息、病史信息 数据完善 TAG
     */
    public final String PHR_HEALTH_INFO_TAG = "tagId_data_complete_phrHealthInfo";
    /**
     * 生活习惯 TAG
     */
    public final String LIFE_STYLE_RECORD_TAG = "tagId_data_complete_phrHealthInfo";


    /**
     * 数据完善统计入口方法
     * 1、查询事务提交前历史数据 2、发送至异步线程做处理
     *
     * @param ucPatientId         患者UC ID
     * @param ucDoctorAssistantId 医生助手UC ID
     * @param beforeDataList      之前的数据
     * @param afterDataList       之后的数据
     * @param completeType        完善数据类型
     */
    public void syncDataComplete(int completeType, Long ucPatientId, Long ucDoctorAssistantId, List afterDataList, List beforeDataList) {
        if (!Objects.equals(completeType,DataCompleteTypeConstant.CHECK_LIAT_COMPLETE) && UserUtil.getRole() != 4 ) return;
        log.info("查询历史数据完善积分并且发送至线程处理 操作类型为:{} 患者ucID:{}  医生助手ucID:{}  变更后数据为:{} 变更前数据为:{}", completeType, ucPatientId, ucDoctorAssistantId, afterDataList, beforeDataList);
        if (CollectionUtils.isEmpty(afterDataList)) return;

        // 分配实现方法
        switch (completeType){
            // 完善基本信息/病历信息
            case  DataCompleteTypeConstant.BASE_INFO_OR_CUSTOM_COMPLETE:
            case  DataCompleteTypeConstant.HISTORY_CUSTOM_COMPLETE: {
               Assert.isTrue(afterDataList.get(0) instanceof PhrHealthInfo ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
               PhrHealthInfo phrHealthInfo = (PhrHealthInfo)afterDataList.get(0);
               // 如果当前存在历史数据则查询出对应的历史记录
               if (phrHealthInfo.getId()!=null){
                   beforeDataList = Collections.singletonList(phrHealthInfoMapper.selectById(phrHealthInfo.getId()));
               }
               break;
           }

            // 生活习惯修改
            case DataCompleteTypeConstant.LIFE_STYLE_RECORD_COMPLETE:{
                Assert.isTrue(afterDataList.get(0) instanceof LifeStyleRecord ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
                LifeStyleRecord lifeStyleRecord = (LifeStyleRecord)afterDataList.get(0);
                // 如果当前存在历史数据则查询出对应的历史记录
                QueryWrapper<LifeStyleRecord> wrapper = new QueryWrapper<>();
                wrapper.lambda().eq(LifeStyleRecord::getUserId, lifeStyleRecord.getUserId()).eq(LifeStyleRecord::getDelFlag,Boolean.FALSE);
                beforeDataList = lifeStyleRecordMapper.selectList(wrapper);
                break;
            }
            // 线下病历数据上传
            case DataCompleteTypeConstant.OFFLINE_CASE_COMPLETE:{
                Assert.isTrue(afterDataList.get(0) instanceof PatientDisease ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
              break;
            }
            // 上传检查单
            case DataCompleteTypeConstant.CHECK_LIAT_COMPLETE: {
                Assert.isTrue(afterDataList.get(0) instanceof Checklist ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
                // 判断检查单发送人是不是医生助手不是医生助手直接return了
                int count = daDoctorAssistantService.count(new LambdaQueryWrapper<DaDoctorAssistant>().eq(DaDoctorAssistant::getUcUserId,ucDoctorAssistantId));
                if (count == 0) return;
                break;
            }
        }
        // 发送到线程
        calculateAndSaveComplete(completeType,ucPatientId,ucDoctorAssistantId,afterDataList,beforeDataList);
    }

    /**
     * 数据完善异步统计
     * 1、计算数据完善度 2、持久化到日志表 3、持久化到统计表
     *
     * @param ucPatientId         患者UC ID
     * @param ucDoctorAssistantId 医生助手UC ID
     * @param beforeDataList      之前的数据
     * @param afterDataList       之后的数据
     * @param completeType        完善数据类型
     */
    @Async
    public void calculateAndSaveComplete(int completeType, Long ucPatientId, Long ucDoctorAssistantId, List afterDataList, List beforeDataList){
        log.info("计算并持久化记录及日志 操作类型为:{} 患者ucID:{}  医生助手ucID:{}  变更后数据为:{} 变更前数据为:{}", completeType, ucPatientId, ucDoctorAssistantId, afterDataList, beforeDataList);
        Integer count = 0;
        // 分配实现方法
        switch (completeType){
            // 完善基本信息
            case  DataCompleteTypeConstant.BASE_INFO_OR_CUSTOM_COMPLETE:{
                Assert.isTrue(afterDataList.get(0) instanceof PhrHealthInfo ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
                count = calculatePatientBaseInfo(beforeDataList,afterDataList.get(0));
                break;
            }
            // 病史信息
            case  DataCompleteTypeConstant.HISTORY_CUSTOM_COMPLETE:{
                Assert.isTrue(afterDataList.get(0) instanceof PhrHealthInfo ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
                count = calculateHistoryCustom(beforeDataList,afterDataList.get(0));
                break;
            }
            // 生活习惯修改
            case DataCompleteTypeConstant.LIFE_STYLE_RECORD_COMPLETE:{
                Assert.isTrue(afterDataList.get(0) instanceof LifeStyleRecord ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
                count = calculateLifeStyleRecord(beforeDataList,afterDataList.get(0));
                break;
            }
            // 线下病历数据上传
            case DataCompleteTypeConstant.OFFLINE_CASE_COMPLETE:{
                Assert.isTrue(afterDataList.get(0) instanceof PatientDisease ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
                count  = this.calculateOfflineCase(afterDataList.get(0));
                break;
            }
            // 患者上传检查单
            case DataCompleteTypeConstant.CHECK_LIAT_COMPLETE:{
                Assert.isTrue(afterDataList.get(0) instanceof Checklist ,()->new BusinessException("数据完善积分计算错误：数据与操作类型不符合") );
                count=1;
                break;
            }
        }
        if (count  == 0){
            log.info("数据完善度无变更");
            return;
        }
        // 保存至日志表
        Long realNum = calculateRealNum(ucPatientId,ucDoctorAssistantId,Long.valueOf(count),completeType);
        DataCompleteLog dataCompleteLog = DataCompleteLog.builder()
                .ucPatientId(ucPatientId)
                .ucDoctorAssistantId(ucDoctorAssistantId)
                .afterData(afterDataList)
                .beforeData(beforeDataList)
                .num(Long.valueOf(count))
                .realNum(realNum)
                .operationType(completeType)
                .changeBy(ucDoctorAssistantId)
                .createBy(ucDoctorAssistantId)
                .changedAt(new Date())
                .createAt(new Date())
                .build();
        dataCompleteLogDao.saveOne(dataCompleteLog);
        // 保存至统计表
        DataCompleteDTO dataCompleteDTO = DataCompleteDTO.builder()
                .ucUserId(ucDoctorAssistantId)
                .businessType(completeType)
                // 注意计入统计表是最终真实分数
                .num(realNum)
                .statType(DataCompleteDTO.MONTH)
                .statDate(LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()))
                .build();
        dataCompleteRemoteApi.saveOrUpdate(dataCompleteDTO);
    }

    /**
     * 【基本信息】 地区；体重；婚姻情况；孕育情况；身高 填写+1（字段覆盖）
     */
    private Integer calculatePatientBaseInfo(List<Object> beforeData,Object phrHealthInfo) {
        if (CollectionUtils.isEmpty(beforeData)) {
            Set<String> newCompleteSet= calculateCompleteField(phrHealthInfo, PHR_HEALTH_INFO_COUNT_FIELD, PHR_HEALTH_INFO_COUNT_FIELD_DEFAULT_MAP,null);
            log.info("新增数据字段:{}",newCompleteSet);
            return newCompleteSet.size();
        }
        return calculateCompleteField(beforeData.get(0), phrHealthInfo, PHR_HEALTH_INFO_COUNT_FIELD, PHR_HEALTH_INFO_COUNT_FIELD_DEFAULT_MAP,null);
    }

    /**
     * 【病史信息】是否吸烟；是否饮酒；运动习惯；睡眠时长 填写+1（字段覆盖）
     */
    private Integer calculateHistoryCustom(List<Object> beforeData,Object phrHealthInfo) {
        if (CollectionUtils.isEmpty(beforeData)) {
            Set<String> newCompleteSet =   calculateCompleteField(phrHealthInfo, HISTORY_CUSTOM_FIELD, HISTORY_CUSTOM_FIELD_DEFAULT_MAP,HISTORY_CUSTOM_FIELD_CUSTOMIZE_MAP);
            log.info("新增数据字段:{}",newCompleteSet);
            return newCompleteSet.size();
        }
        return calculateCompleteField(beforeData.get(0), phrHealthInfo, HISTORY_CUSTOM_FIELD, HISTORY_CUSTOM_FIELD_DEFAULT_MAP,HISTORY_CUSTOM_FIELD_CUSTOMIZE_MAP);
    }

    /**
     * 【线下病历】 姓名；年龄；性别；诊断；处方药品；开始时间；用药周期；病情描述；病历图片；检查检验单 上传字段+1（每条的字段累计）
     */
    private Integer calculateOfflineCase(Object data) {
        return calculateCompleteField(data,  OFFLINE_CASE_FIELD, LOFFLINE_CASE_COMPLETE_DEFAULT_MAP,null).size()+isNestedField(data);
    }


    /**
     * 【生活习惯】
     * 计算患者生活习惯 新增覆盖字段
     *
     * @param lifeStyleRecordList 患者之前上传的所有生活习惯数据
     * @param newData             新的生活习惯数据
     * @return 新增覆盖字段
     */
    private Integer calculateLifeStyleRecord(List<Object> lifeStyleRecordList, Object newData) {
        // 获取所有需要计算的字段
        List<String> fieldNeedComplete = new ArrayList<>(LIFE_STYLE_RECORD_DEFAULT_MAP.keySet());
        // 历史完善度
        Set<String> historyCompleteSet = new HashSet<>();
        // 遍历历史数据获取当前 ， 获取所有字段是否已经填充 记录历史完善度
        for (Object lifeStyleRecord : lifeStyleRecordList) {
            Field[] fields = lifeStyleRecord.getClass().getDeclaredFields();
            for (Field field : fields) {
                if (isCompleteData(lifeStyleRecord, field, fieldNeedComplete, LIFE_STYLE_RECORD_DEFAULT_MAP,null)) {
                    historyCompleteSet.add(field.getName());
                }
            }
        }
        // 新增完善度
        Set<String> newCompleteSet = new HashSet<>();
        // 计算新数据的字段覆盖情况
        Field[] fields = newData.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (isCompleteData(newData, field, fieldNeedComplete, LIFE_STYLE_RECORD_DEFAULT_MAP,null)) {
                newCompleteSet.add(field.getName());
            }
        }
        int count=0;
        // 计算新增字段数量
        for (String fieldName:newCompleteSet){
            if (!historyCompleteSet.contains(fieldName)) count++;
        }
        // 如果变化后字段量 减少了 则返回0
        return Math.max(count, 0);
    }

    /**
     * 计算字段完善数量
     *
     * @return 字段完善数量
     */
    private  Set<String> calculateCompleteField(Object data, List<String> fieldNeedComplete, Map<String, Object> fieldNeedCompleteDefaultMap,Map<String, String> expandFieldMap) {
        Set<String> completeSet = new HashSet<>();
        if (data == null) return completeSet;
        Field[] fields = data.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (isCompleteData(data, field, fieldNeedComplete, fieldNeedCompleteDefaultMap,expandFieldMap)) {
                completeSet.add(field.getName());
            }
        }
        return completeSet;
    }

    /**
     * 判断字段可以算入 数据完善 积分 （为需要计算的字段 && 不是默认值）
     *
     * @param data
     * @param field
     * @param fieldNeedComplete
     * @param fieldNeedCompleteDefaultMap
     * @return
     */
    private boolean isCompleteData(Object data, Field field, List<String> fieldNeedComplete, Map<String, Object> fieldNeedCompleteDefaultMap,Map<String, String> expandFieldMap) {
        boolean needExpand = CollectionUtil.isNotEmpty(expandFieldMap);
        if (fieldNeedComplete.contains(field.getName())) {
            field.setAccessible(true);
            Object fData = null;
            Object expandData = null;
            try {
                fData = field.get(data);
                // 获取拓展字段内容
                if (needExpand){
                    Field expandField = data.getClass().getDeclaredField(expandFieldMap.get(field.getName()));
                    expandField.setAccessible(true);
                    expandData = expandField.get(data);
                }
            } catch (IllegalAccessException e) {
                // 获取字段失败则不计入数量
                log.error("获取字段失败  message:{}", e.getMessage());
                return false;
            } catch (NoSuchFieldException e) {
                log.error("获取字段失败  message:{}", e.getMessage());
                return false;
            }
            // 如果拓展字段不为null
            if(expandFieldMap != null){
                if (fData instanceof String && expandData instanceof String){
                    fData = fData + (String)expandData;
                }
            }
            // 如果和默认值相等则不计入数量
            if (fieldNeedCompleteDefaultMap.get(field.getName()) != null) {
                if (fData instanceof BigDecimal && ((BigDecimal)fData).compareTo(BigDecimal.valueOf((Double) fieldNeedCompleteDefaultMap.get(field.getName())))==0 ){
                    return false;
                }else if ( Objects.equals(fData, fieldNeedCompleteDefaultMap.get(field.getName()))){
                        return false;
                    }
            }
            // 如果字段是空list不计入数量
            if (fData instanceof Collection && ((Collection<?>) fData).isEmpty()) return false;
            // 如果为null不计入数量
            if (fData == null) return false;
            return true;
        }
        return false;
    }

    // 特殊嵌套字段处理
    private Integer isNestedField(Object fData){
        int count = 0;
        if (fData instanceof PatientDisease){
           PatientDisease.PrescriptionInfo prescriptionInfo = ((PatientDisease) fData).getPrescriptionInfo();
           if (prescriptionInfo == null) return 0;
           if (prescriptionInfo.getBeginTime() != null) count ++;
            if (prescriptionInfo.getMedicineCycle() != null) count ++;
        }
        return count;
    }

    /**
     * 计算变化前后 字段完善 数量
     *
     * @param beforeData        变更前
     * @param afterData         变更后
     * @param fieldNeedComplete 需要计算字段
     * @return 覆盖字段数量变化
     */
    private Integer calculateCompleteField(Object beforeData, Object afterData, List<String> fieldNeedComplete, Map<String, Object> fieldNeedCompleteDefaultMap,Map<String, String> expandFieldMap) {
        int count=0;
        Set<String> newCompleteSet =  calculateCompleteField(afterData,  fieldNeedComplete, fieldNeedCompleteDefaultMap,expandFieldMap);
        Set<String> historyCompleteSet = new HashSet<>();
        if (beforeData != null){
            historyCompleteSet = calculateCompleteField(beforeData, fieldNeedComplete, fieldNeedCompleteDefaultMap,expandFieldMap);
        }
        log.info("历史数据字段:{}",historyCompleteSet);
        log.info("新增数据字段:{}",newCompleteSet);
        // 计算新增字段数量
        for (String fieldName:newCompleteSet){
            if (!historyCompleteSet.contains(fieldName)) count++;
        }
        // 如果变化后字段量 减少了 则返回0
        return Math.max(count, 0);
    }

    /**
     * 获取历史数据历史总分
     * @param ucPatientId 患者ID
     * @param ucDoctorAssistantId 医生ID
     * @param operationType 操作类型
     * @return 历史总分
     */
    private Long calculateHistorySumNum(Long ucPatientId , Long ucDoctorAssistantId ,Integer operationType){
        List<DataCompleteLog> dataCompleteLogList = dataCompleteLogDao.getHistoryDataCompleteLogs(ucPatientId,ucDoctorAssistantId,operationType);
        if (CollectionUtils.isEmpty(dataCompleteLogList)){
            return 0L;
        }
        return dataCompleteLogList.stream().map(DataCompleteLog::getRealNum).reduce(Long::sum).orElse(0L);
    }


    /**
     * 计算应该计入的真实分数
     */
    private Long calculateRealNum(Long ucPatientId , Long ucDoctorAssistantId , Long num , Integer operationType){
        Long max = -1L;
        switch (operationType){
            case DataCompleteTypeConstant.BASE_INFO_OR_CUSTOM_COMPLETE:
                 max = (long) this.PHR_HEALTH_INFO_COUNT_FIELD.size();
                break;
            case DataCompleteTypeConstant.HISTORY_CUSTOM_COMPLETE:
                 max = (long) this.HISTORY_CUSTOM_FIELD.size();
                break;
            case DataCompleteTypeConstant.LIFE_STYLE_RECORD_COMPLETE:
                 max = (long) this.LIFESTYLE_RECORD_FIELD.size();
                break;
            default:
                // 默认就是这次新增的分数
                return num;
        }
        // 查询历史总分
        Long old = calculateHistorySumNum(ucPatientId,ucDoctorAssistantId,operationType);
        // 分数溢出部分不计入分数
        if (old>=max) return 0L;
        return old+num>max?max-old:num;
    }
}