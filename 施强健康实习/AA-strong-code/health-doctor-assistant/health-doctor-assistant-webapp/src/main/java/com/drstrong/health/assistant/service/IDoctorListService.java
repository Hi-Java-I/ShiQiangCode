package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.bo.DoctorPageBO;
import com.drstrong.health.assistant.model.dto.DoctorListDTO;
import com.drstrong.health.assistant.model.response.DoctorListCountVO;
import com.drstrong.health.assistant.model.response.DoctorListLogVO;
import com.drstrong.health.common.model.CommonResponse;

import java.util.List;
import java.util.Set;

public interface IDoctorListService {
    /**
     * 新增黑白名单
     * @param request
     * @return
     */
    CommonResponse<Void> addList(DoctorListDTO request);

    /**
     * 删除名单
     * @param request
     * @return
     */
    CommonResponse<Void>  delete(DoctorListDTO request);

    /**
     * 医生 黑白名单分页
     * @param request
     * @return
     */
    Page<DoctorPageBO> doctorPageList(DoctorListDTO request);


    /**
     * 分页获取日志
     * @param request
     * @return
     */
    CommonResponse<Page<DoctorListLogVO>> logPageList(DoctorListDTO request);

    /**
     * 获取医生黑白名单统计
     * @param request
     * @return
     */
    List<DoctorListCountVO> doctorCountList();

    /**
     * 判断医生是否在白名单内
     * @param ucDoctorId
     * @return
     */
    CommonResponse<Boolean> checkDoctorWhiteList(Long ucDoctorId);

    /**
     * 判断医生是否在黑名单内
     * @param ucDoctorId
     * @param type
     * @return
     */
    CommonResponse<Boolean> checkDoctorBlackList(Long ucDoctorId, Integer type);

    /**
     * 获取医生白名单
     * @return
     */
    List<Long> getWhistList();

    /**
     * 获取健管黑名单
     * @return
     * @param listType
     */
    List<Long> getBlackList();

    /**
     * 获取医生白名单
     * @return
     */
    Set<Long> getWhiteUcDoctorIdListByType(Integer doctorAssistantType);

    CommonResponse<Void> addwhiteList(Long doctorId, String doctorName, Integer type);
}
