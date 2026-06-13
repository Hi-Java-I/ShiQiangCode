package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.common.utils.LabelUtils;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorGunnerDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorUnitPriceEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlDoctorUnitPriceMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelJobRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.ILabelService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 枪手医生处理： 上个月，客单价≥2000的医生
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/1/18
 */
@Service
@Slf4j
public class DlDoctorUnitPriceImpl extends ServiceImpl<DlDoctorUnitPriceMapper, DlDoctorUnitPriceEntity> implements ILabelService {

    @Autowired
    private LabelUtils labelUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processStat(LabelJobRequest labelJobRequest) {

        LocalDateTime statDate = Optional.ofNullable(labelJobRequest.getStatDateTime()).orElse(labelUtils.getStatDate(labelJobRequest));
        Date labelDate = labelUtils.localDateToDate(statDate);
        log.info("开始处理枪手医生, labelDate={}", labelDate);

        // 查询大数据表：ads_cms_recom_stat 上个月，客单价≥2000的医生
        List<DoctorGunnerDTO> gunnerDoctorInfos = labelUtils.getGunnerDoctorInfos(statDate);
        log.info("labelDate={} 上个月客单价≥2000的枪手医生数量：{}", labelDate, gunnerDoctorInfos.size());

        if (CollectionUtils.isEmpty(gunnerDoctorInfos)) {
            log.info("过滤后无枪手医生，labelDate={}", labelDate);
            // 此时需要清除历史处理的数据
            LambdaQueryWrapper<DlDoctorUnitPriceEntity> query = Wrappers.<DlDoctorUnitPriceEntity>lambdaQuery()
                    .eq(DlDoctorUnitPriceEntity::getLabelDate, labelDate);
            int count = this.count(query);
            if (count > 0) {
                boolean result = this.remove(query);
                log.info("存在历史处理枪手医生数据{}条，清除这些数据结果：{}", count, result);
            }
            return;
        }

        // 构建参数 生成不活跃记录
        Date today = new Date();
        String labelId = labelUtils.addLabel(LabelEnum.DoctorLabelEnum.GUNNER.getName()
                , LabelEnum.DoctorLabelEnum.GUNNER.getMsg(), LabelEnum.DoctorLabelEnum.GUNNER.getCode());
        List<DlDoctorUnitPriceEntity> gunnerDoctors = new ArrayList<>();
        for (DoctorGunnerDTO gunner : gunnerDoctorInfos) {
            DlDoctorUnitPriceEntity entity = new DlDoctorUnitPriceEntity();
            entity.setDoctorId(gunner.getDoctorId());
            entity.setCreatedAt(today);
            entity.setLabelDate(labelDate);
            entity.setLabelId(labelId);
            entity.setUnitPrice(gunner.getUnitPrice());
            gunnerDoctors.add(entity);
        }
        // 先全部清空当天产生的数据  再全部重新生成
        LambdaQueryWrapper<DlDoctorUnitPriceEntity> query = Wrappers.<DlDoctorUnitPriceEntity>lambdaQuery()
                .eq(DlDoctorUnitPriceEntity::getLabelDate, labelDate);
        int count = this.count(query);
        this.remove(query);
        this.saveBatch(gunnerDoctors);
        log.info("结束处理枪手医生, labelDate={}, 共生成枪手医生数量：{}, 删除上次生成枪手医生数量:{}"
                , labelDate, gunnerDoctors.size(), count);

        // 生成标签结果数据
        labelUtils.generateResult(labelDate, LabelEnum.DoctorLabelEnum.GUNNER.getCode());
    }
}
