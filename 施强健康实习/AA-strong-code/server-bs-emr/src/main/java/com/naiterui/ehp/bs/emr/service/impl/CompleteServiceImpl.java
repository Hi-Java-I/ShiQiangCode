package com.naiterui.ehp.bs.emr.service.impl;

import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.emr.dao.mongo.DataCompleteLogDao;
import com.naiterui.ehp.bs.emr.enums.DataCompleteOperationEnum;
import com.naiterui.ehp.bs.emr.service.IDataCompleteService;
import com.naiterui.ehp.bs.emr.vo.DataCompleteVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class CompleteServiceImpl implements IDataCompleteService {
    @Resource
    private DataCompleteLogDao dataCompleteLogDao;

    @Resource
    private PatientFacade patientFacade;

    private Pair<LocalDateTime, LocalDateTime> getSelectLocalDateTime(DataAnalyseRequest request) {
        LocalDateTime timeFrom = LocalDateTime.of(request.getStatDateBegin(), LocalTime.MIN).with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime timeTo = LocalDateTime.of(request.getStatDateEnd(), LocalTime.MAX).with(TemporalAdjusters.lastDayOfMonth()).plusSeconds(-1);
        return Pair.of(timeFrom, timeTo);
    }

    private Pair<Date, Date> getSelectDateTime(DataAnalyseRequest request) {
        Date timeFrom = DateUtils.localDateTimeToDate(LocalDateTime.of(request.getStatDateBegin(), LocalTime.MIN).with(TemporalAdjusters.firstDayOfMonth()));
        Date timeTo = DateUtils.localDateTimeToDate(LocalDateTime.of(request.getStatDateEnd(), LocalTime.MAX).with(TemporalAdjusters.lastDayOfMonth()).plusSeconds(-1));
        return Pair.of(timeFrom, timeTo);
    }

    private   List<Long>  buildUcPatientIdListQuery(DataAnalyseRequest request) {
        List<Long> ucPatientIdList = null;
        if (StringUtils.isNotBlank(request.getPatientName())) {
            List<Long> ucId = new ArrayList<>();
            Result<List<Long>> longResult = patientFacade.selectUcUserIdByLikeName(request.getPatientName());
            if (longResult.getData() != null) {
                ucId = longResult.getData();
            }
            // 设置ucPatientId查询入参
            ucPatientIdList = ucId;
        }
        if (request.getUcPatientId() != null) {
            Long ucId = request.getUcPatientId();
            // 设置ucPatientId查询入参
            if (ucPatientIdList == null) {
                ucPatientIdList = Collections.singletonList(ucId);
            } else {
                ucPatientIdList.add(ucId);
            }
        }
        return ucPatientIdList;
    }
    @Override
    public List<DataCompleteVO> listDataCompleteLog(DataAnalyseRequest request) {
        Pair<Date,Date> timePair =  getSelectDateTime(request);
        List<Long> ucPatientIdList = buildUcPatientIdListQuery(request);
        List<DataCompleteVO> list = dataCompleteLogDao.listDataCompleteLog(request,ucPatientIdList,timePair.getLeft(),timePair.getRight());
        // 填充患者信息
        fillDataCompletePatient(list);
        fillDataCompleteOperationEnumStr(list);
        return list;
    }

    @Override
    public PageResult<DataCompleteVO> pageDataCompleteLog(DataAnalyseRequest request) {
        Pair<Date,Date> timePair =  getSelectDateTime(request);
        List<Long> ucPatientIdList = buildUcPatientIdListQuery(request);
        PageResult<DataCompleteVO> pageResult = dataCompleteLogDao.pageCompleteLog(request,ucPatientIdList,timePair.getLeft(),timePair.getRight());
        // 填充患者信息
        fillDataCompletePatient(pageResult.getList());
        fillDataCompleteOperationEnumStr(pageResult.getList());
        return pageResult;
    }

    private void fillDataCompletePatient(List<DataCompleteVO> list){
        if (CollectionUtils.isEmpty(list) ) return;
        List<Long> ucUserIdList = list.stream().map(DataCompleteVO::getUcPatientId).collect(Collectors.toList());
        List<PatientVO> patientVOList = patientFacade.selectByUcUserIds(ucUserIdList).getData();
        Map<Long,PatientVO> patientVOMap = Optional.ofNullable(patientVOList).orElse(Collections.emptyList()).stream().collect(Collectors.toMap(PatientVO::getUcUserId,i->i));
        for (DataCompleteVO dataCompleteVO : list) {
            PatientVO patientVO = patientVOMap.get(dataCompleteVO.getUcPatientId());
            if (patientVO == null)continue;
            dataCompleteVO.setPatientId(patientVO.getId());
            dataCompleteVO.setPatientName(StringUtils.isEmpty(patientVO.getName())? patientVO.getNickName() : patientVO.getName());
        }
    }

    /**
     * 填充
     * @param list
     */
    private void fillDataCompleteOperationEnumStr(List<DataCompleteVO> list){
        if (CollectionUtils.isEmpty(list) ) return;
        for (DataCompleteVO i : list) {
            StringBuffer operationTypeListStr = new StringBuffer();
            if (CollectionUtils.isEmpty(i.getOperationTypeList()))continue;
            for (Integer integer : i.getOperationTypeList()) {
                operationTypeListStr.append(DataCompleteOperationEnum.val(integer).getName()).append(";");
            }
            i.setOperationTypeListStr(StringUtils.removeEndIgnoreCase(operationTypeListStr.toString(),";"));
        }
    }

}
