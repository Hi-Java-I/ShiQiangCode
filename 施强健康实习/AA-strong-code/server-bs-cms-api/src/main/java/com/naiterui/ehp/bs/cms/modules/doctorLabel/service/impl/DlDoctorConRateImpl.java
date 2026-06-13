package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.common.utils.LabelUtils;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.constants.LabelConstant;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorConRateDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorConRateEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlDoctorConRateMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelJobRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.GenerateResultService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.ILabelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 跑方率高医生，上个月转化率低于30%
 * dl_doctor_con_rate
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/1/18
 */
@Service
@Slf4j
public class DlDoctorConRateImpl extends ServiceImpl<DlDoctorConRateMapper, DlDoctorConRateEntity> implements ILabelService {

    @Autowired
    private LabelUtils labelUtils;

    @Autowired
    private GenerateResultService generateResultService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processStat(LabelJobRequest labelJobRequest) {
        LocalDateTime localDateTime = Optional.ofNullable(labelJobRequest.getStatDateTime()).orElse(labelUtils.getStatDate(labelJobRequest));
        Date labelDate = labelUtils.localDateToDate(localDateTime);
        List<DoctorConRateDTO> doctorConRateDTOList = labelUtils.getDoctorConRate(localDateTime, LabelConstant.CONVERSION_RATE);
        log.info("labelDate={} 上个月转化率低于30%医生数量：{}", labelDate, doctorConRateDTOList.size());

        if (CollectionUtils.isEmpty(doctorConRateDTOList)) {
            //历史数据处理--清除
            LambdaQueryWrapper<DlDoctorConRateEntity> query = Wrappers.<DlDoctorConRateEntity>lambdaQuery()
                    .eq(DlDoctorConRateEntity::getLabelDate, labelDate);
            int count = this.count(query);
            if (this.count(query) > 0) {
                boolean result = this.remove(query);
                log.info("存在历史处理跑方率高医生数据{}条，清除这些数据结果：{}", count, result);
            }
            return;
        }

        String labelName = LabelEnum.DoctorLabelEnum.CONVERSION.getName();
        String labelId = labelUtils.addLabel(labelName, LabelEnum.DoctorLabelEnum.CONVERSION.getMsg(), LabelEnum.DoctorLabelEnum.CONVERSION.getCode());
        //插入表 dl_doctor_con_rate
        List<DlDoctorConRateEntity> conversionDoctor = new ArrayList<>();
        for (DoctorConRateDTO doctorConRateDTO : doctorConRateDTOList) {
            DlDoctorConRateEntity dlDoctorConRateEntity = new DlDoctorConRateEntity();
            dlDoctorConRateEntity.setConRate(doctorConRateDTO.getConRate());
            dlDoctorConRateEntity.setLabelId(labelId);
            dlDoctorConRateEntity.setDoctorId(doctorConRateDTO.getDoctorId());
            dlDoctorConRateEntity.setLabelDate(labelUtils.localDateToDate(localDateTime));
            dlDoctorConRateEntity.setCreatedAt(new Date());
            conversionDoctor.add(dlDoctorConRateEntity);
        }
        // 先全部清空当天产生的数据  再全部重新生成
        this.remove(Wrappers.<DlDoctorConRateEntity>lambdaQuery().eq(DlDoctorConRateEntity::getLabelDate, labelDate));
        this.saveBatch(conversionDoctor);
        log.info("结束跑方率高医生, labelDate={}, 共生成跑方率高医生数量：{}", labelDate, conversionDoctor.size());
        generateResultHandler(localDateTime);
    }

    private void generateResultHandler(LocalDateTime localDateTime) {
        GenerateResultRequest generateResultRequest = new GenerateResultRequest();
        generateResultRequest.setLabelTemplate(LabelEnum.DoctorLabelEnum.CONVERSION.getCode());
        generateResultRequest.setNowLabelDate(labelUtils.localDateToDate(localDateTime));
        generateResultService.generateResult(generateResultRequest);
    }
}