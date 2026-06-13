package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class CheckRollbackBeforeHandleVO implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_MSG_TITLE = "回滚警告";
    private static final String DEFAULT_MSG_CONTENT = "处理工单已达上限，如果继续处理该工单会自动回滚一条工单，是否继续？";

    @ApiModelProperty("需要处理的工单id")
    private Long workOrderId;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("erpId")
    private String erpId;

    @ApiModelProperty("是否校验成功，如果true说明不回滚  false说明会回滚")
    private boolean success;

    @ApiModelProperty("提示弹窗title")
    private String msgTitle;

    @ApiModelProperty("提示语内容")
    private String msgContent;

    public static CheckRollbackBeforeHandleVO success(Long workOrderId, Long ucUserId, String erpId) {
        CheckRollbackBeforeHandleVO checkRollbackBeforeHandleVO = new CheckRollbackBeforeHandleVO();
        checkRollbackBeforeHandleVO.setWorkOrderId(workOrderId);
        checkRollbackBeforeHandleVO.setUcUserId(ucUserId);
        checkRollbackBeforeHandleVO.setErpId(erpId);
        checkRollbackBeforeHandleVO.setSuccess(true);

        return checkRollbackBeforeHandleVO;
    }

    public static CheckRollbackBeforeHandleVO fail(Long workOrderId, Long ucUserId, String erpId) {
        CheckRollbackBeforeHandleVO checkRollbackBeforeHandleVO = new CheckRollbackBeforeHandleVO();
        checkRollbackBeforeHandleVO.setSuccess(false);
        checkRollbackBeforeHandleVO.setWorkOrderId(workOrderId);
        checkRollbackBeforeHandleVO.setUcUserId(ucUserId);
        checkRollbackBeforeHandleVO.setErpId(erpId);
        checkRollbackBeforeHandleVO.setMsgTitle(DEFAULT_MSG_TITLE);
        checkRollbackBeforeHandleVO.setMsgContent(DEFAULT_MSG_CONTENT);

        return checkRollbackBeforeHandleVO;
    }
}
