package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.common.utils.LabelUtils;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlInactiveDoctorEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlInactiveDoctorMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelJobRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.ILabelService;
import com.naiterui.ehp.bs.cms.modules.user.entity.Doctor;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 处理不活跃医生：注册时间大于15天，15天内没有患者扫码关注且没有新增服务的已备案医生
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/1/18
 */
@Service
@Slf4j
public class DlInactiveDoctorImpl extends ServiceImpl<DlInactiveDoctorMapper, DlInactiveDoctorEntity> implements ILabelService {

    @Autowired
    private LabelUtils labelUtils;

    @Autowired
    private IDoctorService doctorService;

    /**
     * 统计当前时间往前15天的数据
     */
    private static final int statDays = 15;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processStat(LabelJobRequest labelJobRequest) {

        LocalDateTime statDate = Optional.ofNullable(labelJobRequest.getStatDateTime()).orElse(labelUtils.getStatDate(labelJobRequest));
        LocalDateTime statbeginDate = statDate.minusDays(statDays);
        Date labelDate = labelUtils.localDateToDate(statDate);
        log.info("开始处理不活跃医生, labelDate={}", labelDate);

        // 获取所有要统计的医生： 已备案医生
        List<Doctor> list = doctorService.list(Wrappers.<Doctor>lambdaQuery().select(Doctor::getId)
                .eq(Doctor::getRecordStatus, 2).ge(Doctor::getCreatedAt, statbeginDate));
        Set<Long> doctorIds = list.stream().map(Doctor::getId).collect(Collectors.toSet());

        // 查询大数据表：ads_cms_patient_stat 获取前15天内新增了患者关注的医生
        List<Long> addPatientDoctorIds = labelUtils.getPatientIncreaseDoctorIds(statbeginDate, statDate);
        // 查询大数据表：ads_cms_recom_stat 获取前15天内新增了服务的医生
        List<Long> addRecomDoctorIds = labelUtils.getRecomIncreaseDoctorIds(statbeginDate, statDate);
        log.info("labelDate={} 被统计的医生总数量：{}, 前15天内新增了患者关注的医生数量：{}, 前15天内新增服务的医生数量：{}"
                , labelDate, doctorIds.size(), addPatientDoctorIds.size(), addRecomDoctorIds.size());

        // 过滤掉15天内有新增患者 或者 有新增服务的医生  剩下的就是不活跃医生
        if (CollectionUtils.isNotEmpty(addPatientDoctorIds)) {
            doctorIds.removeAll(addPatientDoctorIds);
        }
        if (CollectionUtils.isNotEmpty(addRecomDoctorIds)) {
            doctorIds.removeAll(addRecomDoctorIds);
        }
        log.info("过滤后不活跃医生数为{}，labelDate={}", doctorIds.size(), labelDate);
        if (CollectionUtils.isEmpty(doctorIds)) {
            log.info("过滤后无不活跃医生数据，labelDate={}", labelDate);
            // 此时需要清除历史处理的数据
            int count = this.count();
            if (count > 0) {
                boolean result = this.remove(Wrappers.emptyWrapper());
                log.info("存在历史处理不活跃医生数据{}条，清除这些数据结果：{}", count, result);
            }
            return;
        }

        // 构建参数 生成不活跃记录
        Date today = new Date();
        String labelId = labelUtils.addLabel(LabelEnum.DoctorLabelEnum.INACTIVE.getName()
                , LabelEnum.DoctorLabelEnum.INACTIVE.getMsg(), LabelEnum.DoctorLabelEnum.INACTIVE.getCode());
        List<DlInactiveDoctorEntity> inactiveDoctors = new ArrayList<>();
        for (Long doctorId : doctorIds) {
            DlInactiveDoctorEntity entity = new DlInactiveDoctorEntity();
            entity.setDoctorId(doctorId);
            entity.setCreatedAt(today);
            entity.setLabelDate(labelDate);
            entity.setLabelId(labelId);
            inactiveDoctors.add(entity);
        }
        // 先全部清空产生的不活跃医生数据  再全部重新生成
        int count = this.count();
        this.remove(Wrappers.emptyWrapper());
        this.saveBatch(inactiveDoctors);
        log.info("结束处理不活跃医生, labelDate={}, 共生成不活跃医生数量：{}, 删除上次生成不活跃医生数量:{}"
                , labelDate, inactiveDoctors.size(), count);

        // 生成标签结果数据
        labelUtils.generateResult(labelDate, LabelEnum.DoctorLabelEnum.INACTIVE.getCode());
    }
}
