package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.response.healthResponse.PersonWorkOrderNumRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.*;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.*;
import com.drstrong.health.assistant.feign.AdAssistantFeignClient;
import com.drstrong.health.assistant.feign.IDataStatisticsFeignClient;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.DataStatisticsFeignClientPlus;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.assistant.model.domain.StaffInfo;
import com.drstrong.health.assistant.model.dto.DoctorAssistantSumWorkTimeDTO;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.request.bonus.BonusRequest;
import com.drstrong.health.assistant.model.request.dataStatistics.PerformanceStatisticsReq;
import com.drstrong.health.assistant.model.response.*;
import com.drstrong.health.assistant.model.response.DataAnalyseWorkOrderPointsResp;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceStatisticsResp;
import com.drstrong.health.assistant.model.response.excel.WorkOrderPointExcel;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.util.CommonUtil;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.assistant.util.PageUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.aspectj.weaver.ast.Var;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 医生助手数据中心统计表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Service
@Slf4j
public class DataAnalyseServiceImpl extends ServiceImpl<DataAnalyseMapper, DataAnalyse> implements IDataAnalyseService {

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    private DataAnalyseMapper dataAnalyseMapper;

    @Resource
    private IEffectiveWorkService effectiveWorkService;

    @Resource
    private IWorkPointService workPointService;

    @Resource
    private IDaShiftStatusLogService iDaShiftStatusLogService;

    @Resource
    private EffectiveWorkMapper effectiveWorkMapper;

    @Resource
    private WorkPointMapper workPointMapper;

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Resource
    private IWorkOrderService workOrderService;

    @Resource
    private DaEvaluationWorkOrderMapper daEvaluationWorkOrderMapper;

    @Resource
    private DataStatisticsFeignClientPlus dataStatisticsFeignClientPlus;

    @Resource
    private AdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private NewAdsManagePerformanceDayStatDao newAdsManagePerformanceDayStatDao;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Value("${permission.userIds}")
    private String userIds;

    @Override
    public void  initEffectiveBusinessType(){
        List<EffectiveWork> workList = effectiveWorkMapper.selectList(new LambdaQueryWrapper<EffectiveWork>().eq(EffectiveWork::getBusinessType,0));
        log.info("需要处理:{}数据",workList.size());
        List<Long> workIdList = workList.stream().map(EffectiveWork::getWorkOrderId).collect(Collectors.toList());
        List<WorkOrderInfoRespDto> resultList = Collections.emptyList();
        try {
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrderByIds(workIdList);
            resultList = result.getData();
        } catch (Exception e) {
            log.error("获取中台工单信息失败 e:{}", e.toString());
        }
        Map<Long, WorkOrderInfoRespDto> resultDtoMap = resultList.stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId, i -> i));
        int count = 0;
        for (EffectiveWork effectiveWork:workList){
            log.info("开始处理第:{}条",count);
            WorkOrderInfoRespDto workOrderInfoRespDto =  resultDtoMap.get(effectiveWork.getWorkOrderId());
            if (workOrderInfoRespDto == null) continue;
            effectiveWork.setBusinessType(workOrderInfoRespDto.getBusinessType());
            effectiveWorkService.update(new LambdaUpdateWrapper<EffectiveWork>().eq(EffectiveWork::getId,effectiveWork.getId())
                    .set(EffectiveWork::getBusinessType,effectiveWork.getBusinessType()));
            count ++;
        }
        log.info("处理成功");
    }

    @Override
    public void  initWorkPointBusinessType(){
        List<WorkPoint> workList = workPointMapper.selectList(new LambdaQueryWrapper<WorkPoint>().eq(WorkPoint::getBusinessType,0));
        log.info("需要处理:{}数据",workList.size());
        List<Long> workIdList = workList.stream().map(WorkPoint::getWorkOrderId).collect(Collectors.toList());
        List<WorkOrderInfoRespDto> resultList = Collections.emptyList();
        try {
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrderByIds(workIdList);
            resultList = result.getData();
        } catch (Exception e) {
            log.error("获取中台工单信息失败 e:{}", e.toString());
        }
        Map<Long, WorkOrderInfoRespDto> resultDtoMap = resultList.stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId, i -> i));
        int count = 0;
        for (WorkPoint workPoint :workList){
            log.info("开始处理第:{}条",count);
            WorkOrderInfoRespDto workOrderInfoRespDto =  resultDtoMap.get(workPoint.getWorkOrderId());
            if (workOrderInfoRespDto == null) continue;
            workPoint.setBusinessType(workOrderInfoRespDto.getBusinessType());
            workPointService.update(new LambdaUpdateWrapper<WorkPoint>().eq(WorkPoint::getId, workPoint.getId())
                    .set(WorkPoint::getBusinessType, workPoint.getBusinessType()));
            count ++;
        }
        log.info("处理成功");
    }

    @Override
    public void initDoctorAssistantDataAnalyse(boolean isFirst) {
//        // 如果是上线后初始化则当月的也加上
//        if (isFirst) {
//            log.info("上线后初始化");
//            // 新增当月数据
//            Integer count = saveByMouth(LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()));
//            log.info("新增当月数据共:{}条", count);
//        }
//        // 新增次月数据
//        Integer count = saveByMouth(LocalDate.now().plusMonths(1).with(TemporalAdjusters.firstDayOfMonth()));
//        log.info("新增次月月数据共:{}条", count);
        Integer count = saveByMouth(LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()));
        log.info("新增当月数据共:{}条", count);
    }


    @Override
    public void initNewAddDoctorAssistantDataAnalyse(UserMessage userMessage) {
        log.info("开始新增医生助手数据统计 UserMessage:{}",userMessage);
        com.drstrong.health.common.model.Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(userMessage.getUcUserId()) ;
        Assert.isTrue(daDoctorAssistantVOResult.isSuccess() && daDoctorAssistantVOResult.getData()!=null,()->new BusinessException("获取医生助手信息失败"));
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantVOResult.getData();
        // 新增当月数据
        saveDataAnalyse(daDoctorAssistantVO,LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()));
        // 新增次月数据
        saveDataAnalyse(daDoctorAssistantVO,LocalDate.now().plusMonths(1).with(TemporalAdjusters.firstDayOfMonth()));
    }


    /**
     * 通过日期初始化数据
     *
     * @param localDate
     * @return
     */
    private Integer saveByMouth(LocalDate localDate) {
        List<DaDoctorAssistantVO> daDoctorAssistants;
        Integer count = 0;
        try {
            daDoctorAssistants = daDoctorAssistantFacade.selectAllNotDel().getData();
        } catch (Exception e) {
            log.error("获取医生信息异常 e:{}", e.toString());
            throw new BusinessException("获取医生信息异常");
        }
        if (CollectionUtils.isEmpty(daDoctorAssistants)) return count;
        for (DaDoctorAssistantVO daDoctorAssistantVO : daDoctorAssistants) {
            saveDataAnalyse(daDoctorAssistantVO,localDate);
            count++;
        }
        return count;
    }


    private void saveDataAnalyse(DaDoctorAssistantVO daDoctorAssistantVO,LocalDate localDate){
        DataAnalyse dataAnalyse = DataAnalyse.builder()
                .erpId(daDoctorAssistantVO.getErpId())
                .ucUserId(daDoctorAssistantVO.getUcUserId())
                .realName(daDoctorAssistantVO.getRealName())
                .statType(DataAnalyse.MONTH)
                .statDate(localDate)
                .build();
        // 校验原有数据防止重复插入
        List<DataAnalyse> old = this.list(new LambdaQueryWrapper<DataAnalyse>()
                .eq(DataAnalyse::getErpId, dataAnalyse.getErpId())
                .eq(DataAnalyse::getUcUserId, dataAnalyse.getUcUserId())
                .eq(DataAnalyse::getStatType, DataAnalyse.MONTH)
                .eq(DataAnalyse::getStatDate, dataAnalyse.getStatDate())
        );
        if (CollectionUtil.isNotEmpty(old)) return;
        this.save(dataAnalyse);
    }


    /**
     * 获取同步前一天所在月的时间参数
     * @param time
     * @return
     */
    private static Triple<LocalDateTime, LocalDate, LocalDateTime> getPreviousSyncLocalDateTime(Long time) {
        LocalDate calculateDate = time == null || time.equals(0L) ? LocalDate.now().plusDays(-1) : LocalDateTime.ofEpochSecond(time, 0, ZoneOffset.ofHours(8)).toLocalDate();
        LocalDateTime timeFrom = LocalDateTime.of(calculateDate, LocalTime.MIN).plusDays(-1).with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime timeTo = LocalDateTime.of(calculateDate, LocalTime.MAX).plusDays(-1).with(TemporalAdjusters.lastDayOfMonth());
        return Triple.of(timeFrom, calculateDate, timeTo);
    }

    /**
     * 获取同步当前月的时间参数
     * @param time
     * @return
     */
    private static Triple<LocalDateTime, LocalDate, LocalDateTime> getNowSyncLocalDateTime(Long time) {
        LocalDate calculateDate = time == null || time.equals(0L) ? LocalDate.now() : LocalDateTime.ofEpochSecond(time, 0, ZoneOffset.ofHours(8)).toLocalDate();
        LocalDateTime timeFrom = LocalDateTime.of(calculateDate, LocalTime.MIN).with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime timeTo = LocalDateTime.of(calculateDate, LocalTime.MAX).with(TemporalAdjusters.lastDayOfMonth());
        return Triple.of(timeFrom, calculateDate, timeTo);
    }

    /**
     * 判断是否需要同步前一个月
     */
    private static boolean needSyncPrevious(Long time){
        LocalDateTime nowTime = Objects.isNull(time)?LocalDateTime.now():LocalDateTime.ofEpochSecond(time, 0, ZoneOffset.ofHours(8));
        return Objects.equals(nowTime.getDayOfMonth(),1);
    }



    private Pair<LocalDateTime, LocalDateTime> getSelectLocalDateTime(DataAnalyseRequest request) {
        LocalDateTime timeFrom = LocalDateTime.of(request.getStatDateBegin(), LocalTime.MIN).with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime timeTo = LocalDateTime.of(request.getStatDateEnd(), LocalTime.MAX).with(TemporalAdjusters.lastDayOfMonth()).plusSeconds(-1);
        return Pair.of(timeFrom, timeTo);
    }

    @Override
    public Integer updateTotalCompleteDataNum(Long ucUserId, Integer statType, LocalDate statDate, Long num) {
        log.info("更新数据统计总数 ucUserId:{} statType:{} statDate:{} num:{}", ucUserId, statType, statDate, num);
        return dataAnalyseMapper.updateTotalCompleteDataNum(ucUserId, statType, statDate, num);
    }

    @Override
    public void syncWorkTime(Long time) {
        Triple<LocalDateTime, LocalDate, LocalDateTime> nowSyncLocalDateTime = getNowSyncLocalDateTime(time);
        syncWorkTime(nowSyncLocalDateTime);
        if (needSyncPrevious(time)){
            Triple<LocalDateTime, LocalDate, LocalDateTime> previousSyncLocalDateTime = getPreviousSyncLocalDateTime(time);
            syncWorkTime(previousSyncLocalDateTime);
        }
    }


    public void syncWorkTime(Triple<LocalDateTime, LocalDate, LocalDateTime> timeTriple ) {
        // 获取时间段内所有医生助手坐班时长
        List<DoctorAssistantSumWorkTimeDTO> doctorAssistantSumWorkTimeDTO = this.iDaShiftStatusLogService.getDoctorAssistantSumWorkTimeDTO(timeTriple.getLeft(), timeTriple.getRight());
        log.info("当前坐班时长数据:{}", doctorAssistantSumWorkTimeDTO);
        if (CollectionUtils.isEmpty(doctorAssistantSumWorkTimeDTO)) return;
        // 更新至统计表
        for (DoctorAssistantSumWorkTimeDTO dto : doctorAssistantSumWorkTimeDTO) {
            dataAnalyseMapper.updateTotalWorkingSeconds(dto.getUcUserId(), DataAnalyse.MONTH, timeTriple.getLeft().toLocalDate(), dto.getSumWorkingSeconds());
        }
    }


    @Override
    public void syncEffectiveWork(Long time) {
        Triple<LocalDateTime, LocalDate, LocalDateTime> nowSyncLocalDateTime = getNowSyncLocalDateTime(time);
        syncEffectiveWork(nowSyncLocalDateTime);
        if (needSyncPrevious(time)){
            Triple<LocalDateTime, LocalDate, LocalDateTime> previousSyncLocalDateTime = getPreviousSyncLocalDateTime(time);
            syncEffectiveWork(previousSyncLocalDateTime);
        }
    }



    public void syncEffectiveWork(Triple<LocalDateTime, LocalDate, LocalDateTime> timeTriple) {
        List<DataAnalyseSumDTO> list = effectiveWorkService.getDataAnalyseSumDTO(timeTriple.getLeft(), timeTriple.getRight());
        if (CollectionUtils.isEmpty(list)) {
            log.warn("当前有效工单数据为空,不处理");
            return;
        }
        for (DataAnalyseSumDTO dataAnalyseSumDTO : list) {
            Integer updateNum = dataAnalyseMapper.updateEffectiveWork(dataAnalyseSumDTO.getUcDoctorAssistantId(), DataAnalyse.MONTH, timeTriple.getLeft().toLocalDate(), dataAnalyseSumDTO.getEffectiveCount());
            log.info("更新当前有效工单数的参数为:ucUserId:{},statType:{},statDate:{},effectiveCount:{},更新的条数为:{}", dataAnalyseSumDTO.getUcDoctorAssistantId(), DataAnalyse.MONTH, timeTriple.getLeft().toLocalDate(), dataAnalyseSumDTO.getEffectiveCount(), updateNum);
        }
    }

    @Override
    public void syncWorkPoints(Long time) {
        Triple<LocalDateTime, LocalDate, LocalDateTime> nowSyncLocalDateTime = getNowSyncLocalDateTime(time);
        syncWorkPoints(nowSyncLocalDateTime);
        if (needSyncPrevious(time)){
            Triple<LocalDateTime, LocalDate, LocalDateTime> previousSyncLocalDateTime = getPreviousSyncLocalDateTime(time);
            syncWorkPoints(previousSyncLocalDateTime);
        }
    }


    public void syncWorkPoints(Triple<LocalDateTime, LocalDate, LocalDateTime> timeTriple) {
        List<DataAnalyseSumDTO> list = workPointService.getDataAnalyseSumDTO(timeTriple.getLeft(), timeTriple.getRight());
        log.info("当前工单积分数据:{}", list);
        if (CollectionUtils.isEmpty(list)) return;
        for (DataAnalyseSumDTO dataAnalyseSumDTO : list) {
            dataAnalyseMapper.updateWorkPoints(dataAnalyseSumDTO.getUcDoctorAssistantId(), DataAnalyse.MONTH, timeTriple.getLeft().toLocalDate(), dataAnalyseSumDTO.getPointsCount());
        }
    }



    @Override
    public void syncFinishWork(Long time) {
        Triple<LocalDateTime, LocalDate, LocalDateTime> nowSyncLocalDateTime = getNowSyncLocalDateTime(time);
        syncFinishWork(nowSyncLocalDateTime);
        if (needSyncPrevious(time)){
            Triple<LocalDateTime, LocalDate, LocalDateTime> previousSyncLocalDateTime = getPreviousSyncLocalDateTime(time);
            syncFinishWork(previousSyncLocalDateTime);
        }
    }

    @Override
    public void syncSatisfactionEvaluation(Long time) {
        Triple<LocalDateTime, LocalDate, LocalDateTime> nowSyncLocalDateTime = getNowSyncLocalDateTime(time);
        syncSatisfactionEvaluation(nowSyncLocalDateTime);
        if (needSyncPrevious(time)){
            Triple<LocalDateTime, LocalDate, LocalDateTime> previousSyncLocalDateTime = getPreviousSyncLocalDateTime(time);
            syncSatisfactionEvaluation(previousSyncLocalDateTime);
        }
    }

    public void syncSatisfactionEvaluation(Triple<LocalDateTime, LocalDate, LocalDateTime> timeTriple) {
        List<DataAnalyseSumDTO> list = daEvaluationWorkOrderMapper.getDataAnalyseSumDTO(timeTriple.getLeft(), timeTriple.getRight());
        log.info("当前满意度数据:{}", list);
        if (CollectionUtils.isEmpty(list)) return;
        for (DataAnalyseSumDTO dataAnalyseSumDTO : list) {
            dataAnalyseMapper.updateEvaluationCount(dataAnalyseSumDTO.getUcDoctorAssistantId(), DataAnalyse.MONTH, timeTriple.getLeft().toLocalDate(), dataAnalyseSumDTO.getEvaluationCount());
        }
    }

    public void syncFinishWork(Triple<LocalDateTime, LocalDate, LocalDateTime> timeTriple) {
        List<PersonWorkOrderNumRespDto> listResult = workOrderCenterFeignClient.queryCompleteCount(
                LocalDateTimeUtil.format(timeTriple.getLeft(), IWorkOrderCenterFeignClient.TIME_FORMAT)
                , LocalDateTimeUtil.format(timeTriple.getRight(), IWorkOrderCenterFeignClient.TIME_FORMAT)
        ).getData();
        List<String> erpSnList = listResult.stream().map(PersonWorkOrderNumRespDto::getErpSn).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(erpSnList)) {
            log.info("更新当前工单完成数时,erpSn为空,不处理");
            return;
        }
        log.info("当前工单完成数据:{}", erpSnList);
        List<DaDoctorAssistantVO> dAList = daDoctorAssistantFacade.batchSelectByErpIdList(erpSnList).getData();
        Map<String, DaDoctorAssistantVO> daDoctorAssistantVOMap = Optional.ofNullable(dAList).orElse(Collections.emptyList()).stream().collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, i -> i));
        for (PersonWorkOrderNumRespDto dataAnalyseSumDTO : listResult) {
            DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantVOMap.get(dataAnalyseSumDTO.getErpSn());
            if (daDoctorAssistantVO == null) {
                log.warn("未获取到医助信息,不更新当前工单完成数,erpSn为:{}", dataAnalyseSumDTO.getErpSn());
                continue;
            }
            Integer updateNum = dataAnalyseMapper.updateCompleteWorks(daDoctorAssistantVO.getUcUserId(), DataAnalyse.MONTH, timeTriple.getLeft().toLocalDate(), dataAnalyseSumDTO.getNum());
            log.info("更新当前工单完成数的参数为:ucUserId:{},statType:{},statDate:{},effectiveCount:{},更新的条数为:{}", daDoctorAssistantVO.getUcUserId(), DataAnalyse.MONTH, timeTriple.getLeft().toLocalDate(), dataAnalyseSumDTO.getNum(), updateNum);
        }
    }

    @Override
    public Set<Long> getDoctorAssistantId(){
        Set<Long> set = new HashSet<>();
        try {
            com.drstrong.health.common.model.Result<Set<Long>>  result =  daDoctorAssistantFacade.selectDaDoctorAssistantUcId(1);
            set = result.getData();
        }catch (Exception e){
            log.info("获取医生助手池失败:{}",e.toString());
            throw new BusinessException("获取医生助手池失败");
        }
        return set;
    }

    @Override
    public Set<String> getDoctorAssistantErpSnSet(){
        Set<Long> ucUserIdSet  =   getDoctorAssistantId();
        List<DaDoctorAssistantVO> resultData;
        if (CollectionUtils.isEmpty(ucUserIdSet))return Collections.emptySet();
        try {
            com.drstrong.health.common.model.Result<List<DaDoctorAssistantVO>>  result =  daDoctorAssistantFacade.selectByUcUserIds(new ArrayList<>(ucUserIdSet));
            resultData = result.getData();
        }catch (Exception e){
            log.info("获取医生助手信息失败:{}",e.getMessage());
            throw new BusinessException("获取医生助手池失败");
        }
        return Optional.ofNullable(resultData).orElse(new ArrayList<>()).stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toSet());
    }


    @Override
    public String getDoctorAssistantErpSn(DataAnalyseRequest request){
        Long ucUserId =  UserUtil.getUserId();
        // 如果账号未管理账号则不通过erpSn 筛选
        if (userIds.contains(ucUserId.toString())){
            return request.getErpId();
        }
        String erpSn;
        List<DaDoctorAssistantVO> resultData;
        try {
            com.drstrong.health.common.model.Result<List<DaDoctorAssistantVO>>  result =  daDoctorAssistantFacade.selectByUcUserIds(Collections.singletonList(ucUserId));
            resultData = result.getData();
        }catch (Exception e){
            log.info("获取医生助手信息失败:{}",e.getMessage());
            throw new BusinessException("获取医生助手池失败");
        }
        if (CollectionUtils.isEmpty(resultData)){
            return "";
        }
        String thisErpId = resultData.stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toList()).get(0);
        if (request.getErpId() == null) {
            return thisErpId;
        } else if (Objects.equals(request.getErpId(), thisErpId)) {
            return request.getErpId();
        } else {
            return "";
        }
    }


    @Override
    public String getDoctorAssistantErpSn(BonusRequest request){
        Long ucUserId =  UserUtil.getUserId();
        // 如果账号未管理账号则不通过erpSn 筛选
        if (userIds.contains(ucUserId.toString())){
            return request.getErpId();
        }
        String erpSn;
        List<DaDoctorAssistantVO> resultData;
        try {
            com.drstrong.health.common.model.Result<List<DaDoctorAssistantVO>>  result =  daDoctorAssistantFacade.selectByUcUserIds(Collections.singletonList(ucUserId));
            resultData = result.getData();
        }catch (Exception e){
            log.info("获取医生助手信息失败:{}",e.getMessage());
            throw new BusinessException("获取医生助手池失败");
        }
        if (CollectionUtils.isEmpty(resultData)){
            return "";
        }
        String thisErpId = resultData.stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toList()).get(0);
        if (request.getErpId() == null) {
            return thisErpId;
        } else if (Objects.equals(request.getErpId(), thisErpId)) {
            return request.getErpId();
        } else {
            return "";
        }
    }

    @Override
    public PageResult<DataAnalyseResponse> page(DataAnalyseRequest request) {
        Page page = new Page(request.getPageNo(),request.getPageSize());
        Pair<LocalDateTime,LocalDateTime> timePair =  getSelectLocalDateTime(request);
        request.setErpIdSet(this.getDoctorAssistantErpSnSet());
        request.setErpId(this.getDoctorAssistantErpSn(request));
        return PageUtil.newPageResult(dataAnalyseMapper.page(page,request,timePair.getLeft(),timePair.getRight(),getDoctorAssistantId()));
    }

    @Override
    public List<DataAnalyseResponse> list(DataAnalyseRequest request) {
        Pair<LocalDateTime, LocalDateTime> timePair = getSelectLocalDateTime(request);
        request.setErpIdSet(this.getDoctorAssistantErpSnSet());
        request.setErpId(this.getDoctorAssistantErpSn(request));
        return dataAnalyseMapper.list(request, timePair.getLeft(), timePair.getRight(),getDoctorAssistantId());
    }


    @Override
    public PageResult<DataAnalyseWorkOrderPointsResp> pageEffectiveWork(DataAnalyseRequest request) {
        Page page = new Page(request.getPageNo(),request.getPageSize());
        Pair<LocalDateTime,LocalDateTime> timePair =  getSelectLocalDateTime(request);
        IPage<DataAnalyseWorkOrderPointsResp> effectiveWorkRespIPage =  effectiveWorkMapper.pageEffectiveWork(page,request,timePair.getLeft(),timePair.getRight());
        buildDataAnalyseWorkOrderPointsRespWorkInfo(effectiveWorkRespIPage.getRecords());
        return PageUtil.newPageResult(effectiveWorkRespIPage);
    }

    @Override
    public PageResult<DataAnalyseWorkOrderPointsResp> pageWorkPoints(DataAnalyseRequest request) {
        Page page = new Page(request.getPageNo(), request.getPageSize());
        Pair<LocalDateTime, LocalDateTime> timePair = getSelectLocalDateTime(request);
        IPage<DataAnalyseWorkOrderPointsResp> workOrderPointsRespIPage = workPointMapper.pageWorkPoints(page, request, timePair.getLeft(), timePair.getRight());
        buildDataAnalyseWorkOrderPointsRespWorkInfo(workOrderPointsRespIPage.getRecords());
        return PageUtil.newPageResult(workOrderPointsRespIPage);
    }


    @Override
    public List<WorkOrderPointExcel> excelWorkPoints(DataAnalyseRequest request) {
        Pair<LocalDateTime, LocalDateTime> timePair = getSelectLocalDateTime(request);
        List<DataAnalyseWorkOrderPointsResp> workOrderPointsRespIPage = workPointMapper.listWorkPoints(request, timePair.getLeft(), timePair.getRight());
        buildDataAnalyseWorkOrderPointsRespWorkInfo(workOrderPointsRespIPage);
        List<WorkOrderPointExcel> workOrderPointExcels = new ArrayList<>();
        workOrderPointsRespIPage.forEach(i->{
            WorkOrderPointExcel workOrderPointExcel = WorkOrderPointExcel.builder()
                    .workOrderId(i.getWorkOrderId())
                    .businessTypeDesc(i.getBusinessTypeDesc())
                    .workOrderTask(i.getWorkOrderTask())
                    .reminder(i.getReminder())
                    .pointsNum(i.getPointsNum())
                    .build();
            workOrderPointExcels.add(workOrderPointExcel);
        });
        return workOrderPointExcels;
    }



    @Override
    public List<WorkOrderPointExcel> excelEffectiveWork(DataAnalyseRequest request) {
        Pair<LocalDateTime, LocalDateTime> timePair = getSelectLocalDateTime(request);
        List<DataAnalyseWorkOrderPointsResp> workOrderPointsRespIPage = effectiveWorkMapper.listEffectiveWork(request, timePair.getLeft(), timePair.getRight());
        buildDataAnalyseWorkOrderPointsRespWorkInfo(workOrderPointsRespIPage);
        List<WorkOrderPointExcel> workOrderPointExcels = new ArrayList<>();
        workOrderPointsRespIPage.forEach(i->{
            WorkOrderPointExcel workOrderPointExcel = WorkOrderPointExcel.builder()
                    .workOrderId(i.getWorkOrderId())
                    .businessTypeDesc(i.getBusinessTypeDesc())
                    .workOrderTask(i.getWorkOrderTask())
                    .reminder(i.getReminder())
                    .build();
            workOrderPointExcels.add(workOrderPointExcel);
        });
        return workOrderPointExcels;
    }

    @Override
    public void initCheck(Long time) {
        LocalDate dealDate = DateUtil.getFirstDayOfMonthByTimestamp(time);
        List<DataAnalyse> monthInitDataList = this.list(new LambdaQueryWrapper<DataAnalyse>()
                .eq(DataAnalyse::getStatType, DataAnalyse.MONTH)
                .eq(DataAnalyse::getStatDate, dealDate)
                .last("limit 1")
        );
        if (CollUtil.isEmpty(monthInitDataList)) {
            log.info("医生助手统计数据更新，未查询到当月初始化信息：{}", dealDate);
            saveByMouth(dealDate);
        }
    }

    @Override
    public PageResult<PerformanceStatisticsResp> listPerformanceStatistics(PerformanceStatisticsReq request) {
        // 默认查询当天
        if (StrUtil.isEmpty(request.getStartDate()) || StrUtil.isEmpty(request.getEndDate())) {
            request.setStartDate(DateUtil.localDateConvertToStr(LocalDate.now()));
            request.setEndDate(DateUtil.localDateConvertToStr(LocalDate.now()));
        }
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        if (daDoctorAssistantVO == null) {
            log.info("查询不到医生助手信息，无法查询业绩统计数据,用户id：{}", UserUtil.getUserId());
            throw new BusinessException("查询不到当前医生助手信息");
        }
        // 查询部门信息
        Set<Long> jurisdictionDeptIds = getJurisdictionDeptIds(UserUtil.getUserId(), daDoctorAssistantVO.getErpId());
        request.setUc_user_id(String.valueOf(UserUtil.getUserId()));
        request.setDepartment_id(new ArrayList<>(jurisdictionDeptIds));
        request.setOrderField(CommonUtil.toCamelCase(request.getOrderField()));
        // 查询绩效列表
        IPage<NewAdsManagePerformanceDayStatEntity> resultPage = newAdsManagePerformanceDayStatDao.listPerformanceStatistics(new Page<>(request.getOffset(), request.getLimit()), request);
        List<PerformanceStatisticsResp> collect = resultPage.getRecords().stream().map(this::buildPerformanceStatisticsResp).collect(Collectors.toList());
        return new PageResult<>(collect, (int) resultPage.getTotal(), request.getLimit(), request.getOffset());
    }

    private Set<Long> getJurisdictionDeptIds(Long ucUserId, String erpId) {
        try {
            com.drstrong.health.common.model.Result<StaffInfo> staffInfoResult = adAssistantFeignClient.getBaseInfoAndJurisdictionDeptIds(ucUserId, erpId);
            log.info("查询管辖部门信息 getBaseInfoAndJurisdictionDeptIds, result={}", staffInfoResult);
            return staffInfoResult.getData().getJurisdictionDeptIds();
        } catch (Exception e) {
            log.error("查询管辖部门信息失败", e);
        }
        return new HashSet<>();
    }

    private PerformanceStatisticsResp buildPerformanceStatisticsResp(NewAdsManagePerformanceDayStatEntity i) {
        PerformanceStatisticsResp resp = new PerformanceStatisticsResp();
        resp.setErp_id(i.getErpId());
        resp.setUc_user_id(String.valueOf(i.getUserId()));
        resp.setReal_name(i.getUserName());
        resp.setJob_name(i.getJobName());
        resp.setWorking_hours(i.getWorkingHours());
        resp.setComplete_work_order_cnt(i.getCompleteWorkOrderCnt());
        resp.setSatisfied_cnt(i.getSatisfiedCnt());
        resp.setDissatisfied_cnt(i.getDissatisfiedCnt());
        resp.setRollback_over_three_cnt(i.getRollbackOverThreeCnt());
        resp.setExcellent_case_cnt(new BigDecimal(i.getExcellentCaseCnt()));
        resp.setBenifits(i.getBenefitSales().subtract(i.getRefundSales()).divide(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP));
        return resp;
    }


    public void buildDataAnalyseWorkOrderPointsRespWorkInfo(List<DataAnalyseWorkOrderPointsResp> list) {
        if (CollectionUtils.isEmpty(list)) return;
        List<Long> idList = list.stream().map(dataAnalyseWorkOrderPointsResp -> Long.parseLong(dataAnalyseWorkOrderPointsResp.getWorkOrderId())).collect(Collectors.toList());
        List<WorkOrderInfoRespDto> resultList = Collections.emptyList();
        try {
            Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryWorkOrderByIds(idList);
            resultList = result.getData();
        } catch (Exception e) {
            log.error("获取中台工单信息失败 e:{}", e.toString());
        }
        List<LeTaoWorkOrderVO> leTaoWorkOrderVOS = workOrderService.buildLeTaoWorkOrderVOList(resultList);
        Map<Long, LeTaoWorkOrderVO> resultDtoMap = leTaoWorkOrderVOS.stream().collect(Collectors.toMap((LeTaoWorkOrderVO leTaoWorkOrderVO) -> Long.parseLong(leTaoWorkOrderVO.getWorkOrderId()), i -> i));
        for (DataAnalyseWorkOrderPointsResp resp : list) {
            LeTaoWorkOrderVO workOrderInfoRespDto = resultDtoMap.get(Long.parseLong(resp.getWorkOrderId()));
            if (workOrderInfoRespDto == null) continue;
            BeanUtil.copyProperties(workOrderInfoRespDto,resp);
        }
    }

}
