package com.drstrong.health.assistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import com.drstrong.health.assistant.dao.DataCompleteMapper;
import com.drstrong.health.assistant.entity.DataComplete;
import com.drstrong.health.assistant.model.dto.DataCompleteDTO;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.response.DataAnalyseDataCompeteResp;
import com.drstrong.health.assistant.service.IDataAnalyseService;
import com.drstrong.health.assistant.service.IDataCompleteService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * <p>
 * 医生助手数据完善统计表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Service
@Slf4j
public class DataCompleteServiceImpl extends ServiceImpl<DataCompleteMapper, DataComplete> implements IDataCompleteService {

    @Resource
    private DataCompleteMapper dataCompleteMapper;
    @Resource
    private IDataAnalyseService dataAnalyseService;

    @Override
    public void updateOrSaveDataComplete(DataCompleteDTO dataCompleteDTO) {
        // 如果查询存在历史数据则更新
        Long oldId = dataCompleteMapper.selectAllByUcUserIdAndStatDateAndDataCompletesAndBusinessType(dataCompleteDTO.getUcUserId(),dataCompleteDTO.getStatType(),dataCompleteDTO.getStatDate(),dataCompleteDTO.getBusinessType());
        if (oldId != null){
            log.info("更新历史数据完善度统计表 id:{} num:{}",oldId,dataCompleteDTO.getNum());
            dataCompleteMapper.addCountById(oldId,dataCompleteDTO.getNum());
            // 更新统计表总数
            dataAnalyseService.updateTotalCompleteDataNum(dataCompleteDTO.getUcUserId(),dataCompleteDTO.getStatType(),dataCompleteDTO.getStatDate(),dataCompleteDTO.getNum());
            return;
        }
        // 如果不存在则历史数据则新增
        DataComplete dataComplete = DataComplete.builder()
                .ucUserId(dataCompleteDTO.getUcUserId())
                .businessType(dataCompleteDTO.getBusinessType())
                .totalCompleteDataNum(dataCompleteDTO.getNum())
                .statType(dataCompleteDTO.getStatType())
                .statDate(dataCompleteDTO.getStatDate())
                .createdBy(dataCompleteDTO.getUcUserId())
                .changedBy(dataCompleteDTO.getUcUserId())
                .build();
        log.info("新增数据完善度统计表数据 dataCompleteDTO:{}",dataCompleteDTO);
        this.save(dataComplete);
        // 更新统计表总数
        dataAnalyseService.updateTotalCompleteDataNum(dataCompleteDTO.getUcUserId(),dataCompleteDTO.getStatType(),dataCompleteDTO.getStatDate(),dataCompleteDTO.getNum());
    }


    private Pair<LocalDateTime, LocalDateTime> getSelectLocalDateTime(DataAnalyseRequest request) {
        LocalDateTime timeFrom = LocalDateTime.of(request.getStatDateBegin(), LocalTime.MIN).with(TemporalAdjusters.firstDayOfMonth());
        LocalDateTime timeTo = LocalDateTime.of(request.getStatDateEnd(), LocalTime.MAX).with(TemporalAdjusters.lastDayOfMonth()).plusSeconds(-1);
        return Pair.of(timeFrom, timeTo);
    }

    @Override
    public DataAnalyseDataCompeteResp listDataComplete(DataAnalyseRequest request) {
        DataAnalyseDataCompeteResp dataAnalyseDataCompeteResp = new DataAnalyseDataCompeteResp();
        Pair<LocalDateTime,LocalDateTime> timePair =  getSelectLocalDateTime(request);
        List<DataComplete> list = baseMapper.listDataComplete(request,timePair.getLeft(),timePair.getRight());
        if (CollectionUtils.isEmpty(list)) return dataAnalyseDataCompeteResp;
        list.forEach(i->{
            switch (i.getBusinessType()){
                case DataCompleteTypeConstant.BASE_INFO_OR_CUSTOM_COMPLETE: dataAnalyseDataCompeteResp.setBaseInfoNum(i.getTotalCompleteDataNum());
                    break;
                case DataCompleteTypeConstant.HISTORY_CUSTOM_COMPLETE: dataAnalyseDataCompeteResp.setHistoryCustomNum(i.getTotalCompleteDataNum());
                    break;
                case DataCompleteTypeConstant.LIFE_STYLE_RECORD_COMPLETE: dataAnalyseDataCompeteResp.setLifeStyleRecordNum(i.getTotalCompleteDataNum());
                    break;
                case DataCompleteTypeConstant.OFFLINE_CASE_COMPLETE: dataAnalyseDataCompeteResp.setOfflineCaseNum(i.getTotalCompleteDataNum());
                    break;
                case DataCompleteTypeConstant.CHECK_LIAT_COMPLETE: dataAnalyseDataCompeteResp.setCheckListNum(i.getTotalCompleteDataNum());
                    break;
                default:
                    log.error("获取数据完善度类型异常 list:{}",list);
            }
        });
        return dataAnalyseDataCompeteResp;
    }
}
