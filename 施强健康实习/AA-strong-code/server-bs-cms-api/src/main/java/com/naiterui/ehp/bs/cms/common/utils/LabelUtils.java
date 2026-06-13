package com.naiterui.ehp.bs.cms.common.utils;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.constants.LabelConstant;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorConRateDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorGunnerDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorSalesDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlLabelInfoEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.AdsCmsPatientStatMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.AdsCmsRecomStatMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.AdsHuihuiDoctorSalesMonthStatMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlLabelInfoMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelAddRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelJobRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.GenerateResultService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 医生便签相关
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/2/14
 */
@Component
@Slf4j
public class LabelUtils {

    @Autowired
    private DlLabelInfoMapper dlLabelInfoMapper;

    @Autowired
    private DoctorLabelService doctorLabelService;

    @Autowired
    private GenerateResultService generateResultService;

    @Autowired
    private AdsCmsRecomStatMapper adsCmsRecomStatMapper;

    @Autowired
    private AdsCmsPatientStatMapper adsCmsPatientStatMapper;

    @Autowired
    private AdsHuihuiDoctorSalesMonthStatMapper adsHuihuiDoctorSalesMonthStatMapper;

    /**
     * 处理时间 当日16:00,昨日预警：当日0:00，当周一0:00，每月一号0:00 触发
     *
     * @param labelJobRequest
     * @return
     */
    public LocalDateTime getStatDate(LabelJobRequest labelJobRequest) {
        LocalDateTime localDateTime = LocalDateTime.now();
        LabelEnum.LabelTypeEnum labelTypeEnum = LabelEnum.LabelTypeEnum.getEnumByLabelType(labelJobRequest.getLabelType()).get();
        switch (labelTypeEnum) {
            case TODAY:
                // 计算出今日 00:00:00
                localDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
                break;
            case WEEK:
                // 计算出上周一 00:00:00
                localDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).with(DayOfWeek.MONDAY).minusDays(7);
                break;
            case MONTH:
                // 计算出上个月的 1 号 00:00:00
                localDateTime = LocalDateTime.of(
                        localDateTime.getYear(),
                        localDateTime.getMonth().minus(1),
                        1,
                        0,
                        0,
                        0);
            default:
        }
        return localDateTime;
    }

    /**
     * 日期格式化
     *
     * @param localDateTime
     * @return
     */
    public Date dateFormat(LocalDateTime localDateTime) throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return simpleDateFormat.parse(localDateTime.toString());
    }

    /**
     * 日期格式化 不抛异常
     *
     * @param localDateTime
     * @return
     */
    public Date localDateToDate(LocalDateTime localDateTime) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            return simpleDateFormat.parse(localDateTime.toString());
        } catch (ParseException e) {
            log.error("日期转换异常，localDateTime={}", localDateTime);
            throw new RuntimeException("日期转换异常，localDateTime=" + localDateTime);
        }
    }

    public String addLabel(String labelName, String labelDefinition, Integer template) {
        LabelAddRequest request = new LabelAddRequest();
        List<Integer> labelVisibleList = new ArrayList<>();
        labelVisibleList.add(1);
        labelVisibleList.add(2);
        request.setLabelType(LabelConstant.LABEL_TYPE_SYSTEM);
        request.setLabelTemplate(template);
        request.setLabelName(labelName);
        request.setLabelDefinition(labelDefinition);
        //默认设置CMS 和销售端 都可见
        request.setLabelVisibleList(labelVisibleList);
        Wrapper<DlLabelInfoEntity> ew = Wrappers.<DlLabelInfoEntity>lambdaUpdate()
                .eq(DlLabelInfoEntity::getLabelName, request.getLabelName())
                .eq(DlLabelInfoEntity::getLabelStatus, LabelConstant.LABEL_STATUS_NORMAL);
        DlLabelInfoEntity dlLabelInfoEntity = Optional.ofNullable(dlLabelInfoMapper.selectOne(ew)).orElseGet(DlLabelInfoEntity::new);
        return Optional.ofNullable(dlLabelInfoEntity.getLabelId()).orElseGet(() -> doctorLabelService.addSystemLabel(request));
    }

    public void generateResult(Date labelDate, Integer labelTemplate) {
        GenerateResultRequest request = new GenerateResultRequest();
        request.setLabelTemplate(labelTemplate);
        request.setNowLabelDate(labelDate);
        generateResultService.generateResult(request);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<DoctorConRateDTO> getDoctorConRate(LocalDateTime localDateTime, BigDecimal conRate) {
        //查询大数据表：ads_cms_sales_stat_new 获取上月医生转化率数据
        return adsCmsRecomStatMapper.getDoctorConRate(localDateTime, conRate);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public  List<DoctorSalesDTO> getDoctorSales(LocalDateTime localDateTime) {
        //查询大数据表：ads_huihui_doctor_sales_month_stat 获取上月医生销售额数据
        return adsHuihuiDoctorSalesMonthStatMapper.getDoctorSales(localDateTime);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<Long> getPatientIncreaseDoctorIds(LocalDateTime statbeginDate, LocalDateTime statDate) {
        // 查询大数据表：ads_cms_patient_stat 获取前15天内新增了患者关注的医生
        return adsCmsPatientStatMapper.getIncreaseDoctorIds(statbeginDate, statDate);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<Long> getRecomIncreaseDoctorIds(LocalDateTime statbeginDate, LocalDateTime statDate) {
        // 查询大数据表：ads_cms_recom_stat 获取前xx时间内新增了服务的医生
        return adsCmsRecomStatMapper.getIncreaseDoctorIds(statbeginDate, statDate);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<DoctorGunnerDTO> getGunnerDoctorInfos(LocalDateTime statDate) {
        // 查询大数据表：ads_cms_recom_stat 上个月，客单价≥2000的医生
        return adsCmsRecomStatMapper.getGunnerDoctorInfos(statDate);
    }
}
