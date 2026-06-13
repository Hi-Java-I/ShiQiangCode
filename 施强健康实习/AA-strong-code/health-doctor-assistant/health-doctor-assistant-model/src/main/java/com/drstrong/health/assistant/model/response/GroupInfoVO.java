package com.drstrong.health.assistant.model.response;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.imapi.domain.vo.ConsultInfoVO;
import com.drstrong.health.imapi.domain.vo.ConsultRecentlyVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.print.Doc;
import java.util.List;

/**
 * 群组基本信息
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class GroupInfoVO {

    /**
     * 群类型,0医患群、1医生团队群
     */
    @ApiModelProperty(value = "群类型,0医患群、1医生团队群 2、患者和医助群聊",required = true)
    private Integer groupType;

    /**
     *  群组id
     */
    @ApiModelProperty(value = "群组id",required = false)
    private String groupId;

    /**
     * groupBusinessId 私聊为医生ID
     */
    @ApiModelProperty(value = "业务ID 私聊为医生ID",required = false)
    private String groupBusinessId;

    /**
     * 问诊信息
     */
    @ApiModelProperty(value = "问诊信息",required = true)
    private ConsultInfoVO consultInfo;

    /**
     *  医生设置的诊费 (接口不返回该参数)
     */
    @ApiModelProperty(value = "诊费",required = false)
    private String charge;

    /**
     * 诊费信息（全病程优化1.3健管端展示）
     */
    @ApiModelProperty(value = "问诊信息",required = true)
    private ConsultRecentlyVO consultRecently;

    /**
     *  医生信息
     */
    @ApiModelProperty(value = "医生信息",required = true)
    private DoctorInfoVO doctorInfo;

    /**
     *  患者信息
     */
    @ApiModelProperty(value = "患者信息",required = true)
    private GroupMemberInfoVO patientInfo;

    /**
     *  销售信息
     */
    @ApiModelProperty(value = "销售信息",required = false)
    private List<GroupMemberInfoVO> assistantInfos;

    /**
     *  医助信息
     */
    @ApiModelProperty(value = "医助信息",required = true)
    private List<GroupMemberInfoVO> doctorAssistantInfos;

    /**
     *  医助信息
     */
    @ApiModelProperty(value = "辅助医生信息",required = false)
    private List<GroupMemberInfoVO> doctorHelperInfos;

    /**
     *  医院名称
     */
    @ApiModelProperty(value = "医院名称",required = false)
    private String hospitalName;

    /**
     *  科室名称
     */
    @ApiModelProperty(value = "科室名称",required = false)
    private String doctorDepartmentName;

    /**
     *  销售erpId
     */
    @ApiModelProperty(value = "销售erpId",required = false)
    private String bdErpId;

    /**
     *  销售部门名称
     */
    @ApiModelProperty(value = "销售部门名称",required = false)
    private String bdDepartmentName;

    @ApiModelProperty(value = "绑定的BD信息",required = false)
    private GroupMemberInfoVO bindAssistant;
    /**
     *  患者备注
     */
    @ApiModelProperty(value = "患者备注",required = false)
    private String patientRemark;

    /**
     *  合作医院名称
     */
    @ApiModelProperty(value = "合作医院名称")
    private String hospitalFollowName = "杭州桐庐施强互联网医院";

    /**
     *  合作医院logo
     */
    @ApiModelProperty(value = "合作医院logo")
    private String hospitalFollowUrl = "https://file.drstrong.cn/frontend/hospital-zj/strong.png";

    @ApiModelProperty("医患加入项目标签信息")
    private List<UserJoinProjectInfoVO.ProjectInfoVO> doctorPatientProjectLabelInfoList;
}
