package com.naiterui.ehp.bs.cms.modules.represent.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ApprovalStatusVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/7
 * @Description:
 */
@DS(DsName.EHP)
public interface ApprovalProcessMapper {


    /**
     * 同步流程状态
     * @param approvalStatusVOS
     */
    void  updateApprovalProcess(@Param("list")List<ApprovalStatusVO> approvalStatusVOS);

    /**
     * 获取医生流程状态
     * @param approveStatus
     * @param delFlag
     * @return
     */
    List<String> getDoctorIds(@Param("approveStatus") Integer approveStatus, @Param("delFlag") Integer delFlag);


    /**
     * 获取 审批中的流程状态
     * @return
     */
    Set<Long> selectApprovalProcessStatus();


    /**
     * 获取流程id
     * @param approvalId
     * @return
     */
    String getIdByWorkflowId(Long approvalId);
}