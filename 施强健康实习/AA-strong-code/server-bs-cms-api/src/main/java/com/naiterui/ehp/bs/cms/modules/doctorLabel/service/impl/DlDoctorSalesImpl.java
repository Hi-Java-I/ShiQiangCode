package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.common.utils.LabelUtils;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorSalesDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorSalesEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlDoctorSalesMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.LabelJobRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.GenerateResultService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.ILabelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 尾部/腰部/头部/名医医生标签数据 dl_doctor_sales
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/1/18
 */
@Service
@Slf4j
public class DlDoctorSalesImpl extends ServiceImpl<DlDoctorSalesMapper, DlDoctorSalesEntity> implements ILabelService {

    @Autowired
    private LabelUtils labelUtils;

    @Autowired
    private GenerateResultService generateResultService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processStat(LabelJobRequest labelJobRequest) {
        LocalDateTime localDateTime = Optional.ofNullable(labelJobRequest.getStatDateTime()).orElse(labelUtils.getStatDate(labelJobRequest));
        Date labelDate = labelUtils.localDateToDate(localDateTime);
        List<DoctorSalesDTO> doctorSalesDTO = labelUtils.getDoctorSales(localDateTime);
        log.info("labelDate={} 尾部/腰部/头部/名医医生数量：{}", labelDate, doctorSalesDTO.size());

        if (CollectionUtils.isEmpty(doctorSalesDTO)) {
            //历史数据处理--清除
            LambdaQueryWrapper<DlDoctorSalesEntity> query = Wrappers.<DlDoctorSalesEntity>lambdaQuery()
                    .eq(DlDoctorSalesEntity::getLabelDate, labelDate);
            int count = this.count(query);
            if (this.count(query) > 0) {
                boolean result = this.remove(query);
                log.info("存在历史处理尾部/腰部/头部/名医医生数据{}条，清除这些数据结果：{}", count, result);
            }
            return;
        }

        //计算总金额以及添加标签模板
        for (DoctorSalesDTO salesDTO : doctorSalesDTO) {
            //总销售额相加
            BigDecimal totalSales = salesDTO.getHXtISales()
                    .add(salesDTO.getTXtISales())
                    .add(salesDTO.getHXtIiSales())
                    .add(salesDTO.getTXtIiSales())
                    .add(salesDTO.getHChineseSales())
                    .add(salesDTO.getTChineseSales())
                    .add(salesDTO.getMainHlSales())
                    .add(salesDTO.getRoutineHlSales())
                    .add(salesDTO.getHUsSales())
                    .add(salesDTO.getTUsSales())
                    .divide(new BigDecimal(100));
            salesDTO.setTotalSales(totalSales);
            salesDTO.setType(amountJudge(totalSales));
        }

        Map<Integer, List<DoctorSalesDTO>> listMap = doctorSalesDTO.stream().collect(Collectors.groupingBy(DoctorSalesDTO::getType));
        List<DlDoctorSalesEntity> doctorSalesList = new ArrayList<>();
        generateTail(listMap.get(LabelEnum.DoctorLabelEnum.TAIL.getCode()), localDateTime, doctorSalesList);
        generateWaist(listMap.get(LabelEnum.DoctorLabelEnum.WAIST.getCode()), localDateTime, doctorSalesList);
        generateHead(listMap.get(LabelEnum.DoctorLabelEnum.HEAD.getCode()), localDateTime, doctorSalesList);
        generateFamous(listMap.get(LabelEnum.DoctorLabelEnum.FAMOUS.getCode()), localDateTime, doctorSalesList);
        //插入表 dl_doctor_con_rate
        this.remove(Wrappers.<DlDoctorSalesEntity>lambdaQuery().eq(DlDoctorSalesEntity::getLabelDate, labelDate));
        this.saveBatch(doctorSalesList);
        log.info("结束尾部/腰部/头部/名医医生, labelDate={}, 共生成尾部/腰部/头部/名医医生数量：{}", labelDate, doctorSalesList.size());
        generateResultHandler(localDateTime);
    }

    private void generateResultHandler(LocalDateTime localDateTime) {
        List<Integer> salesEnum = LabelEnum.DoctorLabelEnum.getSalesEnum();
        for (Integer type : salesEnum) {
            GenerateResultRequest generateResultRequest = new GenerateResultRequest();
            generateResultRequest.setLabelTemplate(type);
            generateResultRequest.setNowLabelDate(labelUtils.localDateToDate(localDateTime));
            generateResultService.generateResult(generateResultRequest);
        }
    }

    private void generateTail(List<DoctorSalesDTO> doctorSalesList, LocalDateTime localDateTime, List<DlDoctorSalesEntity> doctorSalesEntities) {
        if(CollectionUtils.isEmpty(doctorSalesList)){
            return;
        }
        //生成尾部标签
        String labelId = labelUtils.addLabel(String.valueOf(localDateTime.getYear()).substring(2) + "年" + localDateTime.getMonthValue() + "月"
                + LabelEnum.DoctorLabelEnum.TAIL.getName(), LabelEnum.DoctorLabelEnum.TAIL.getMsg(), LabelEnum.DoctorLabelEnum.TAIL.getCode());
        for (DoctorSalesDTO doctorSalesDTO : doctorSalesList) {
            DlDoctorSalesEntity dlDoctorSalesEntity = new DlDoctorSalesEntity();
            dlDoctorSalesEntity.setSales(doctorSalesDTO.getTotalSales());
            dlDoctorSalesEntity.setLabelId(labelId);
            dlDoctorSalesEntity.setDoctorId(doctorSalesDTO.getDoctorId());
            dlDoctorSalesEntity.setLabelDate(labelUtils.localDateToDate(localDateTime));
            dlDoctorSalesEntity.setCreatedAt(new Date());
            doctorSalesEntities.add(dlDoctorSalesEntity);
        }
    }

    private void generateWaist(List<DoctorSalesDTO> doctorSalesList, LocalDateTime localDateTime, List<DlDoctorSalesEntity> doctorSalesEntities) {
        if(CollectionUtils.isEmpty(doctorSalesList)){
            return;
        }
        //生成腰部标签
        String labelId = labelUtils.addLabel(String.valueOf(localDateTime.getYear()).substring(2) + "年" + localDateTime.getMonthValue() + "月"
                + LabelEnum.DoctorLabelEnum.WAIST.getName(), LabelEnum.DoctorLabelEnum.WAIST.getMsg(), LabelEnum.DoctorLabelEnum.WAIST.getCode());
        for (DoctorSalesDTO doctorSalesDTO : doctorSalesList) {
            DlDoctorSalesEntity dlDoctorSalesEntity = new DlDoctorSalesEntity();
            dlDoctorSalesEntity.setSales(doctorSalesDTO.getTotalSales());
            dlDoctorSalesEntity.setLabelId(labelId);
            dlDoctorSalesEntity.setDoctorId(doctorSalesDTO.getDoctorId());
            dlDoctorSalesEntity.setLabelDate(labelUtils.localDateToDate(localDateTime));
            dlDoctorSalesEntity.setCreatedAt(new Date());
            doctorSalesEntities.add(dlDoctorSalesEntity);
        }
    }

    private void generateHead(List<DoctorSalesDTO> doctorSalesList, LocalDateTime localDateTime, List<DlDoctorSalesEntity> doctorSalesEntities) {
        if(CollectionUtils.isEmpty(doctorSalesList)){
            return;
        }
        //生成头部标签
        String labelId = labelUtils.addLabel(String.valueOf(localDateTime.getYear()).substring(2) + "年" + localDateTime.getMonthValue() + "月"
                + LabelEnum.DoctorLabelEnum.HEAD.getName(), LabelEnum.DoctorLabelEnum.HEAD.getMsg(), LabelEnum.DoctorLabelEnum.HEAD.getCode());
        for (DoctorSalesDTO doctorSalesDTO : doctorSalesList) {
            DlDoctorSalesEntity dlDoctorSalesEntity = new DlDoctorSalesEntity();
            dlDoctorSalesEntity.setSales(doctorSalesDTO.getTotalSales());
            dlDoctorSalesEntity.setLabelId(labelId);
            dlDoctorSalesEntity.setDoctorId(doctorSalesDTO.getDoctorId());
            dlDoctorSalesEntity.setLabelDate(labelUtils.localDateToDate(localDateTime));
            dlDoctorSalesEntity.setCreatedAt(new Date());
            doctorSalesEntities.add(dlDoctorSalesEntity);
        }
    }

    private void generateFamous(List<DoctorSalesDTO> doctorSalesList, LocalDateTime localDateTime, List<DlDoctorSalesEntity> doctorSalesEntities) {
        if(CollectionUtils.isEmpty(doctorSalesList)){
            return;
        }
        //生成名医标签
        String labelId = labelUtils.addLabel(String.valueOf(localDateTime.getYear()).substring(2) + "年" + localDateTime.getMonthValue() + "月"
                + LabelEnum.DoctorLabelEnum.FAMOUS.getName(), LabelEnum.DoctorLabelEnum.FAMOUS.getMsg(), LabelEnum.DoctorLabelEnum.FAMOUS.getCode());
        for (DoctorSalesDTO doctorSalesDTO : doctorSalesList) {
            DlDoctorSalesEntity dlDoctorSalesEntity = new DlDoctorSalesEntity();
            dlDoctorSalesEntity.setSales(doctorSalesDTO.getTotalSales());
            dlDoctorSalesEntity.setLabelId(labelId);
            dlDoctorSalesEntity.setDoctorId(doctorSalesDTO.getDoctorId());
            dlDoctorSalesEntity.setLabelDate(labelUtils.localDateToDate(localDateTime));
            dlDoctorSalesEntity.setCreatedAt(new Date());
            doctorSalesEntities.add(dlDoctorSalesEntity);
        }
    }

    /**
     * 销售额区间判断
     *
     * @param totalSales
     */
    public Integer amountJudge(BigDecimal totalSales) {
        Integer code = 1;
        //判断在哪个区间
        if (totalSales.compareTo(new BigDecimal(LabelEnum.DoctorLabelEnum.WAIST.getAmount())) == 1) {
            code = LabelEnum.DoctorLabelEnum.WAIST.getCode();
            if (totalSales.compareTo(new BigDecimal(LabelEnum.DoctorLabelEnum.HEAD.getAmount())) == 1) {
                code = LabelEnum.DoctorLabelEnum.HEAD.getCode();
                if (totalSales.compareTo(new BigDecimal(LabelEnum.DoctorLabelEnum.FAMOUS.getAmount())) == 1) {
                    code = LabelEnum.DoctorLabelEnum.FAMOUS.getCode();
                }
            }
        }
        return code;
    }
}
