package com.naiterui.ehp.bs.emr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.dto.checklist.SendChecklistDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.dto.ChecklistDTO;
import com.naiterui.ehp.bs.emr.dto.ChecklistListDTO;
import com.naiterui.ehp.bs.emr.dto.PictureChecklistSendDTO;
import com.naiterui.ehp.bs.emr.dto.UploadChecklistDTO;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mysql.Checklist;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistCommonVO;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistListVO;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistRemindUploadParam;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;

import java.util.List;


/**
 * <p>
 * 检查单主表 服务类
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
public interface IChecklistService extends IService<Checklist> {

    /**
     * 检查表单填写初始化因素
     *
     * @param
     * @return
     */
    ChecklistVO checklistItemInit(Long checklistId);

    /**
     * 检查表单录入
     *
     * @param checklistDTO
     */
    void checklistItemFill(ChecklistDTO checklistDTO) throws BusinessException;

    /**
     * 根据患者id 及处方Id获取检查单列表
     *
     * @param recommendNo
     * @return
     */
    List<ChecklistVO> checklistByRecommendNo(String recommendNo, Integer limit);

    /**
     * 医助检查单列表
     *
     * @param checklistListDTO
     * @return
     */
    PageResult<ChecklistListVO> checklistList(ChecklistListDTO checklistListDTO) throws BusinessException;

    /**
     * 发送检查单自定义消息提醒
     *
     * @param groupId
     * @param serialNumber
     * @return
     */
    Long sendChecklistMessage(String serialNumber, Long groupId, String ucDoctorName, String ucPatientName, Long ucPatientId,Long ucDoctorId) throws BusinessException;

    /**
     * 发送检查单
     * @param dto
     * @return
     */
    Long checklistSend(SendChecklistDTO dto);

    /**
     * 系统发送检查单自定义消息提醒
     */
    Long sendChecklistMessageByAdmin(String serialNumber, Long groupId, String ucDoctorName, String ucPatientName, Long ucPatientId,Long ucDoctorId);

    /**
     * 用户线上上传检查单
     *
     * @param checklistId
     * @param recommendId
     * @return
     */
    void onlineUploadChecklistFile(Long checklistId, String recommendId, Integer type, Long groupId,Integer groupType) throws BusinessException;

    /**
     * 检查单提醒后上传
     */
    void checklistRemindAfterUpload(ChecklistRemindUploadParam checklistRemindUploadParam);

    /**
     * 检查单轮播图
     *
     * @param checklistId
     * @return
     */
    List<String> banner(Long checklistId, Integer limit);

    /**
     * 检查单详情
     *
     * @param checklistId
     * @param flag        是否显示全部表单(包含空值)
     * @return
     */
    ChecklistVO checklistDetail(Long checklistId, Boolean flag);


    /**
     * 线下处方上传
     *
     * @param checklistClinicalDTO
     * @return
     */
    boolean offlineUploadChecklistFile(ChecklistClinicalDTO checklistClinicalDTO);

    /**
     * 线下处方上传检查单
     * */
    ChecklistClinicalDTO offlineUploadChecklistFileWithGet(ChecklistClinicalDTO checklistClinicalDTO);

    /**
     * 获取处方检查单信息
     *
     * @param serialNumber
     * @return
     */
    List<ChecklistSimpleVO> getCheckListInfoByPresSerialNumber(String serialNumber);

    /**
     * 检查单是否上传
     *
     * @param serialNumber
     * @return
     */
    Integer getCheckListIfUpload(String serialNumber);

    /**
     * 检查单列表
     *
     * @param recomIds
     * @param recommendType
     * @return
     */
    List<ChecklistVO> getChecklistCount(List<Long> recomIds, Integer recommendType);

    Boolean getCheckInfo(Long checkId);

    /**
     * 分页检查单列表
     *
     * @param param
     */
    PageResult<ChecklistCommonVO> getChecklistPage(HealthArchivesParam param);

    /**
     * 移除线下处方检查单信息
     * @param presOfflineId
     * @throws BusinessException
     */
    void removeCheckList(Long presOfflineId) throws BusinessException;

    /**
     * 移除线下病历检查单信息
     * @param caseId
     * @throws BusinessException
     */
    void removeCheckListByCaseId(String caseId) throws BusinessException;

    /**
     *
     * @param serialNumber
     * @return
     */
    List<ChecklistSimpleVO> getCheckListInfoByPresSerialNumbers(List<String> serialNumber);

    /**
     * 获取处方检查单信息
     * @param patientId
     * @param beginTime
     * @param endTime
     * @return
     */
    List<ChecklistSimpleVO> getAllCheckListInfoBetween(Long patientId, Long beginTime, Long endTime);

    /**
     * 上传检查单
     * @param dto
     * @throws BusinessException
     */
    void uploadChecklistFile(UploadChecklistDTO dto) throws BusinessException;

    /**
     * 检查单上传邀请消息
     * @param dto
     * @throws BusinessException
     */
    void checklistUploadInviteMessage(UploadChecklistDTO dto) throws BusinessException;

    /**
     * cms上传检查单图片
     * @param sendDTO
     * @throws BusinessException
     */
    void saveChecklistPicture(PictureChecklistSendDTO sendDTO) throws BusinessException;

    void saveChecklistInfo(PatientDisease save);


    /**
     * 上传病情咨询检查单
     *
     * @param dto
     * @return
     */
    ChecklistSimpleVO uploadMedicalConsultationChecklist(ChecklistClinicalDTO dto);

}
