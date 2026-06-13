package com.naiterui.ehp.bs.cms.modules.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ExistFailureReasonsBO;
import com.naiterui.ehp.bs.cms.modules.user.entity.Doctor;
import com.naiterui.ehp.bs.cms.modules.user.request.DoctorInfoRequest;
import com.naiterui.ehp.bs.cms.modules.user.request.SearchDoctorRequest;
import com.naiterui.ehp.bs.cms.modules.user.vo.*;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordInfoVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public interface IDoctorService extends IService<Doctor> {

    PageVO<DoctorPageVO> queryPage(PageParamsVO pageParamsVO, DoctorPageVO doctorVO);

    DoctorDetailsVO getDoctorDetailsVO(Long doctorId);

    DoctorAuthDetailsVO getDoctorAuditDetailsVO(Long doctorId, boolean stagingFlag) throws BusinessException;

    RecordInfoVO recordInfo(Long doctorId, boolean stagingFlag);

    List<StandardDictVO> getStandardDict();

    void updateRecordInfo(RecordInfoVO recordInfoVO) throws BusinessException;

    String uploadFileBanner(Long doctorId, Integer type, MultipartFile file) throws IOException;

    String uploadFile(Long doctorId, Integer type, MultipartFile file) throws IOException;

    /**
     * 获取已有的审核未通过原因
     * @return
     */
    List<ExistFailureReasonsBO> getFailureReasons(Integer type);

    /**
     * 修改认证备案未通过原因
     * @param id 未通过原因id
     * @param value 未通过原因
     */
    void modifyFailureReasons(Long id, String value, Integer type) throws BusinessException;

    /**
     * 上传医生至监管平台
     * @param doctorIdList
     */
    ResponseEntity uploadToRecord(List<Long> doctorIdList) throws BusinessException;

    /**
     * 医生批量同意备案
     * @param doctorIdList
     * @return
     * @throws BusinessException
     */
    ResponseEntity uploadToAgreeRecord(List<Long> doctorIdList) throws BusinessException;

    /**
     * 获取指定的医生数据
     * @return
     */
    List<DoctorVO> findList(String name,List<Long> ids);

    /**
     * 医生修改满意度开关
     * @param doctorId
     * @param status
     * @return
     */
    ResponseEntity modifyEvaluationFlag(Long doctorId, Integer status) throws BusinessException;

    /**
     * 内部信息列表
     * @param list
     * @return
     */
    List<DoctorPageVO> innerList(List<Long> list);

    /**
     * 批量获取用户姓名
     * @param list
     * @return
     */
    List<DoctorPageVO> userList(List<Long> list);

    ResponseEntity getDoctorListByCityInfo(SearchDoctorRequest request);


    void recordExport(HttpServletRequest request, HttpServletResponse response) throws Exception;

    /**
     * 查询身份证到期的医生
     */
    List<LicenceVO> getIdCardExpireMapByDoctorIdentityCardExpireDayList(List<Integer> doctorIdentityCardExpireDayList);

    void authAuditNew(DoctorInfoRequest doctorInfoRequest) throws BusinessException;

    Set<Long> handleDepartmentId(Long departmentId);

    Set<Long> handleCityId(Long cityId);

    List<DoctorInfoVO> queryDoctorInfoByUcIds(List<Long> ucDoctorIds);

    List<com.drstrong.health.user.vo.doctor.DoctorVO> selectByDoctorIdList(List<String> doctorIds);

    List<DoctorDetailsVO> details(List<Long> doctorIds);
}

