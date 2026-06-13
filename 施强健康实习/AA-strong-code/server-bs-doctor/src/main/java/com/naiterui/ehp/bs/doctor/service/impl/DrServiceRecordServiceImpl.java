package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.DoctorServiceRecordRequest;
import com.drstrong.health.common.vo.evaluation.DoctorServiceRecordVO;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.ServiceRecord;
import com.naiterui.ehp.bs.doctor.domain.SynthesisedEvaluation;
import com.naiterui.ehp.bs.doctor.dto.DoctorServiceRecordDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DrServiceRecordMapper;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.AreaDoctorInfoVO;
import com.naiterui.ehp.bs.doctor.service.IDrServiceRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 医生服务记录 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Service
@Slf4j
public class DrServiceRecordServiceImpl extends ServiceImpl<DrServiceRecordMapper, ServiceRecord> implements IDrServiceRecordService {

    @Autowired
    private ImServiceApi imServiceApi;

    @Override
    public PageResult<DoctorServiceRecordVO> getServiceRecordList(DoctorServiceRecordRequest request) throws BusinessException {
        IPage<SynthesisedEvaluationVO> page = new Page<>(request.getPageNo(), request.getPageSize());
        Page<DoctorServiceRecordVO> pageResult = this.baseMapper.getDoctorServiceRecordList(page, request);
        return new PageResult<>(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getSize(), (int) pageResult.getCurrent());
    }

    @Override
    public DoctorServiceRecordVO getDetailById(Long id) throws BusinessException {
        Assert.notNull(id, "服务记录ID不能为null");
        DoctorServiceRecordVO vo = this.baseMapper.getDetailById(id);
        if (ObjectUtil.isNull(vo)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "服务记录不存在");
        }
        vo.setAgencyName(AgencyTypeEnum.getDescriptionByValue(vo.getAgencyId()));
        if (ObjectUtil.isNotNull(vo.getUcDoctorId()) && ObjectUtil.isNotNull(vo.getUcPatientId())) {
            CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(vo.getUcDoctorId(), vo.getUcPatientId());
            vo.setGroupId(response.getData());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchServiceRecord(List<DoctorServiceRecordDTO> list) {
        List<ServiceRecord> records = new ArrayList<>();
        for (DoctorServiceRecordDTO dto : list) {
            dto.fillPushDate();
            ServiceRecord serviceRecord = BeanUtil.copyProperties(dto, ServiceRecord.class);
            records.add(serviceRecord);
        }
        this.saveBatch(records);
    }

    @Override
    public void delRecordByUcDoctorIdAndMonth(List<Long> doctorIds, String month) {
        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate firstDay = yearMonth.atDay(1);
        LocalDate lastDay = yearMonth.atEndOfMonth();
        Wrapper<ServiceRecord> wrapper = Wrappers.<ServiceRecord>lambdaUpdate()
                .in(ServiceRecord::getDoctorId, doctorIds)
                .between(ServiceRecord::getStatisticsDate, firstDay, lastDay)
                .set(ServiceRecord::getDelFlag, DelFlagEnum.YES.getValue());
        this.update(null, wrapper);
    }
}
