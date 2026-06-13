package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;

import com.drstrong.health.message.model.request.QueryOrgInfoRequest;
import com.drstrong.health.message.model.request.QueryOrgUserRequest;
import com.drstrong.health.message.model.request.QueryUserInfoRequest;
import com.drstrong.health.message.model.response.middleground.OrgAndUserInfoResponse;
import com.drstrong.health.message.model.response.middleground.OrgAndUserResponse;
import com.drstrong.health.message.model.response.middleground.OrgResponse;
import com.drstrong.health.message.model.response.middleground.UserQueryResponse;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelImportEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.*;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author liping
 * @since 2022/1/11
 */
public interface DoctorLabelService {

    /**
     * 系统标签/自定义标签分页查询接口
     * @param request
     * @return
     */
    PageVO<LabelVO> queryLabelPage(QueryLabelPageRequest request);

    /**
     * 查询标签信息接口
     * @param request
     * @return
     */
    LabelDefInfoVO queryLabel(LabelBaseRequest request);

    /**
     * 新增自定义标签接口
     * @param request
     */
    void addLabel(LabelAddRequest request) throws BusinessException;

    /**
     * 新增系统标签接口
     * @param request
     */
    String addSystemLabel(LabelAddRequest request);

    /**
     * 编辑系统标签/自定义标签接口
     * @param request
     */
    void editLabel(LabelEditRequest request) throws BusinessException;

    /**
     * 删除系统标签/自定义标签接口
     * @param request
     */
    void delLabel(LabelBaseRequest request) throws BusinessException;

    /**
     * 标签详情信息接口
     * @param request
     * @return
     */
    LabelVO labelDetail(LabelBaseRequest request);

    /**
     * 标签详情-医生列表分页查询接口
     * @param request
     * @return
     */
    PageVO<DoctorInfoVO> queryDoctorLabelPage(QueryDoctorLabelPageRequest request);

    /**
     * 系统标签/自定义标签更新记录查询接口
     * @param request
     * @return
     */
    PageVO<LabelRecordVO> queryDoctorLabelHistoryPage(QueryDoctorLabelHistoryRequest request);

    /**
     * 自定义标签批量新增医生接口
     * @param request
     */
    void batchAddDoctor(DoctorLabelRequest request);

    /**
     * 自定义标签根据id搜索医生接口
     * @param request
     * @return
     */
    DoctorInfoVO queryDoctorById(QueryDoctorRequest request);

    /**
     * 自定义标签批量删除医生接口
     * @param request
     */
    void batchDelDoctor(DoctorLabelRequest request);

    List<FieldInfoVO> getFieldList(String fieldName);


    PageVO<LabelAnalysisVO> getAnalysisVOPage( LabelQueryVO labelQueryVO) throws BusinessException;

    /**
     * 开始生成标签
     */
    void startProcessLabel(LabelJobRequest labelJobRequest);

    List<LabelInfoVO> getLabels(Integer systemType, String labelName);

    void export(LabelQueryVO labelQueryVO, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;

    OrgAndUserResponse userAndOrgAndCount(Integer orgId) ;

    OrgAndUserInfoResponse queryOrgUserInfo(QueryOrgUserRequest queryOrgUserRequest);

    List<Long> listUserIdsByOrgSonIds(QueryOrgInfoRequest queryOrgInfoRequest);

    List<OrgResponse> orgListByIds(QueryOrgInfoRequest queryOrgInfoRequest);

    List<UserQueryResponse> userListByIds(QueryUserInfoRequest queryUserInfoRequest);

    List<LabelImportVO> checkLabelExcel(MultipartFile file, String labelId) throws BusinessException;

    List<DlDoctorLabelImportEntity> importLabelResult(String excelBatchId, String labelId);
}
