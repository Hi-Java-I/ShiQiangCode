package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.DoctorServiceRecordRequest;
import com.drstrong.health.common.vo.evaluation.DoctorServiceRecordVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.ServiceRecord;
import com.naiterui.ehp.bs.doctor.dto.DoctorServiceRecordDTO;

import java.util.List;

/**
 * <p>
 * 医生服务记录 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
public interface IDrServiceRecordService extends IService<ServiceRecord> {


    /**
     * 服务记录分页列表
     *
     * @param request
     * @return
     */
    PageResult<DoctorServiceRecordVO> getServiceRecordList(DoctorServiceRecordRequest request) throws BusinessException;


    /**
     * 服务记录详情
     *
     * @param id
     * @return
     * @throws BusinessException
     */
    DoctorServiceRecordVO getDetailById(Long id) throws BusinessException;


    /**
     * 删除服务记录
     *
     * @param doctorIds
     * @param month
     */
    void delRecordByUcDoctorIdAndMonth(List<Long> doctorIds, String month);


    /**
     * 批量保存服务记录
     *
     * @param list
     */
    void batchServiceRecord(List<DoctorServiceRecordDTO> list);
}
