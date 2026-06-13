package com.drstrong.health.assistant.model.response.excellentCase;

import com.drstrong.health.assistant.model.dto.ExcellentCaseUploadDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class CheckExcellentCaseUploadVO implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_CHECK_MSG_TITLE = "校验结果";
    private static final String DEFAULT_SAVE_MSG_TITLE = "保存结果";
    private static final String DEFAULT_CHECK_SUCCESS_CONTENT = "校验成功";
    private static final String DEFAULT_SAVE_SUCCESS_CONTENT = "保存成功";

    @ApiModelProperty("是否成功")
    private boolean success;

    @ApiModelProperty("提示弹窗title")
    private String msgTitle;

    @ApiModelProperty("提示语内容")
    private String msgContent;

    @JsonIgnore
    @ApiModelProperty("优秀案例")
    private List<ExcellentCaseUploadDTO> cases;

    public void doCheckSuccess() {
        this.setSuccess(true);
        this.setMsgTitle(DEFAULT_CHECK_MSG_TITLE);
        this.setMsgContent(DEFAULT_CHECK_SUCCESS_CONTENT);
    }

    public void doCheckFail(String msg) {
        this.setSuccess(false);
        this.setMsgTitle(DEFAULT_CHECK_MSG_TITLE);
        this.setMsgContent(msg);
    }

    public static CheckExcellentCaseUploadVO checkSuccess() {
        CheckExcellentCaseUploadVO checkExcellentCaseUploadVO = new CheckExcellentCaseUploadVO();
        checkExcellentCaseUploadVO.setSuccess(true);
        checkExcellentCaseUploadVO.setMsgTitle(DEFAULT_CHECK_MSG_TITLE);
        checkExcellentCaseUploadVO.setMsgContent(DEFAULT_CHECK_SUCCESS_CONTENT);
        return checkExcellentCaseUploadVO;
    }

    public static CheckExcellentCaseUploadVO checkFail(String msg) {
        CheckExcellentCaseUploadVO checkExcellentCaseUploadVO = new CheckExcellentCaseUploadVO();
        checkExcellentCaseUploadVO.setSuccess(false);
        checkExcellentCaseUploadVO.setMsgTitle(DEFAULT_CHECK_MSG_TITLE);
        checkExcellentCaseUploadVO.setMsgContent(msg);
        return checkExcellentCaseUploadVO;
    }

    public static CheckExcellentCaseUploadVO saveSuccess() {
        CheckExcellentCaseUploadVO checkExcellentCaseUploadVO = new CheckExcellentCaseUploadVO();
        checkExcellentCaseUploadVO.setSuccess(true);
        checkExcellentCaseUploadVO.setMsgTitle(DEFAULT_SAVE_MSG_TITLE);
        checkExcellentCaseUploadVO.setMsgContent(DEFAULT_SAVE_SUCCESS_CONTENT);
        return checkExcellentCaseUploadVO;
    }

    public static CheckExcellentCaseUploadVO saveFail(String msg) {
        CheckExcellentCaseUploadVO checkExcellentCaseUploadVO = new CheckExcellentCaseUploadVO();
        checkExcellentCaseUploadVO.setSuccess(false);
        checkExcellentCaseUploadVO.setMsgTitle(DEFAULT_SAVE_MSG_TITLE);
        checkExcellentCaseUploadVO.setMsgContent(msg);
        return checkExcellentCaseUploadVO;
    }
}
