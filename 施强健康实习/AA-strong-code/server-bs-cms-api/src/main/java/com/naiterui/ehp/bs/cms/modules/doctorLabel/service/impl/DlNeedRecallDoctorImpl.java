package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.common.utils.LabelUtils;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlNeedRecallDoctorEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlNeedRecallDoctorMapper;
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
 * 需召回医生：注册时间大于30天，曾经有过已购服务且30天内没有新增服务的已备案医生
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/1/18
 */
@Service
@Slf4j
public class DlNeedRecallDoctorImpl extends ServiceImpl<DlNeedRecallDoctorMapper, DlNeedRecallDoctorEntity> implements ILabelService {

    @Autowired
    private LabelUtils labelUtils;

    @Autowired
    private IDoctorService doctorService;

    /**
     * 统计当前时间往前30天的数据
     */
    private static final int statDays = 30;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processStat(LabelJobRequest labelJobRequest) {

        LocalDateTime statDate = Optional.ofNullable(labelJobRequest.getStatDateTime()).orElse(labelUtils.getStatDate(labelJobRequest));
        LocalDateTime statbeginDate = statDate.minusDays(statDays);
        Date labelDate = labelUtils.localDateToDate(statDate);
        log.info("开始处理需召回医生, labelDate={}", labelDate);

        // 获取所有要统计的医生： 已备案医生
        List<Doctor> list = doctorService.list(Wrappers.<Doctor>lambdaQuery().select(Doctor::getId)
                .eq(Doctor::getRecordStatus, 2).ge(Doctor::getCreatedAt, statbeginDate));
        Set<Long> doctorIds = list.stream().map(Doctor::getId).collect(Collectors.toSet());

        // 查询大数据表：ads_cms_recom_stat 获取前30天内新增了服务的医生
        List<Long> addRecomDoctorIds = labelUtils.getRecomIncreaseDoctorIds(statbeginDate, statDate);
        log.info("labelDate={} 被统计的需召回医生总数量：{}, 前30天内新增服务的医生数量：{}"
                , labelDate, doctorIds.size(), addRecomDoctorIds.size());

        // 过滤掉有新增服务的医生  剩下的就是需召回医生
        if (CollectionUtils.isNotEmpty(addRecomDoctorIds)) {
            doctorIds.removeAll(addRecomDoctorIds);
        }
        log.info("过滤后需召回医生数为{}，labelDate={}", doctorIds.size(), labelDate);
        if (CollectionUtils.isEmpty(doctorIds)) {
            log.info("过滤后无需召回医生数据，labelDate={}", labelDate);
            // 此时需要清除历史处理的数据
            int count = this.count();
            if (count > 0) {
                boolean result = this.remove(Wrappers.emptyWrapper());
                log.info("存在历史处理需召回医生数据{}条，清除这些数据结果：{}", count, result);
            }
            return;
        }

        // 构建参数 生成需召回医生记录
        Date today = new Date();
        String labelId = labelUtils.addLabel(LabelEnum.DoctorLabelEnum.RECALL.getName()
                , LabelEnum.DoctorLabelEnum.RECALL.getMsg(), LabelEnum.DoctorLabelEnum.RECALL.getCode());
        List<DlNeedRecallDoctorEntity> recallDoctors = new ArrayList<>();
        for (Long doctorId : doctorIds) {
            DlNeedRecallDoctorEntity entity = new DlNeedRecallDoctorEntity();
            entity.setDoctorId(doctorId);
            entity.setCreatedAt(today);
            entity.setLabelDate(labelDate);
            entity.setLabelId(labelId);
            recallDoctors.add(entity);
        }
        // 先全部清空产生的所有需召回医生数据  再全部重新生成
        int count = this.count();
        this.remove(Wrappers.emptyWrapper());
        this.saveBatch(recallDoctors);
        log.info("结束处理需召回医生, labelDate={}, 共生成需召回医生数量：{}, 删除上次生成需召回医生数量:{}"
                , labelDate, recallDoctors.size(), count);

        // 生成标签结果数据
        labelUtils.generateResult(labelDate, LabelEnum.DoctorLabelEnum.RECALL.getCode());
    }
}
