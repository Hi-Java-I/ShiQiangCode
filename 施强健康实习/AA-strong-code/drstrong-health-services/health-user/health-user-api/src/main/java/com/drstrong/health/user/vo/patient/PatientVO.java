package com.drstrong.health.user.vo.patient;

import com.drstrong.health.common.sensitive.annotation.SensitiveIdCard;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author Mars
 * @description 患者VO
 * @createDate 2021/9/1 20:56
 */
@Data
public class PatientVO {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("用户id")
    private Long partyUserId;

    @ApiModelProperty("用户微信openId")
    private String openId;

    @ApiModelProperty("用户微信unionId（假的）")
    private String unionId;

    @ApiModelProperty("app用户微信openId")
    private String appOpenId;

    @ApiModelProperty("真实姓名")
    private String name;

    @ApiModelProperty("认证状态 0：未认证；1：已认证")
    private Integer status;

    @ApiModelProperty("性别  0：女 1：男  2：未知")
    private Integer gender;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("城市信息")
    private Integer cityId;

    @ApiModelProperty("联系电话")
    private String phone;

    @ApiModelProperty("患者已登陆token")
    private String token;

    @ApiModelProperty("身高")
    private Integer height;

    @ApiModelProperty("体重")
    private Integer weight;

    @ApiModelProperty("注册时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("账户状态0:正常，1:禁用")
    private Integer accountStatus;

    @ApiModelProperty("昵称")
    private String nickName;

    @ApiModelProperty("婚姻状况：0未婚；1已婚")
    private Integer maritalStatus;

    @ApiModelProperty("推广来源，第一个推荐患者关注公众号的医生，如果患者是自己搜索关注则无此记录")
    private Long recomDoctor;


    @ApiModelProperty("患者标签类型，0：默认无标签；1：有效患者标签")
    private Integer labelType;

    @ApiModelProperty("注册来源  0：未知；1：自主注册；2：医生推荐；3：DM引流；4：咨询活动注册")
    private Integer registSource;

    @ApiModelProperty("取消关注 0：未知；1：未取消；2：已取消")
    private Integer cancel;

    @ApiModelProperty("取消关注时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date cancelAt;

    @ApiModelProperty("测试帐号状态：0正式，1测试")
    private Integer type;

    @ApiModelProperty("首次上传病例标签。0:未上传；1:已上传")
    private Integer firstCaseTag;

    @ApiModelProperty("设备编号")
    private String deviceSn;

    @ApiModelProperty("机型")
    private String model;

    @ApiModelProperty("登录IP")
    private String ip;

    @ApiModelProperty("登录地")
    private String loginAddr;

    @ApiModelProperty("身份证号")
    @SensitiveIdCard
    private String idCard;

    @ApiModelProperty("出生日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date birthday;

    @ApiModelProperty("修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    @ApiModelProperty("机构id，关联cms_record_agency表")
    private Integer agencyId;

    @ApiModelProperty("微信unionId")
    private String wxUnionId;

    @ApiModelProperty("用户中心的userId")
    private Long ucUserId;

    private Integer informationStatus;

    @ApiModelProperty("就诊医院")
    private String hospital;

    @ApiModelProperty("是否绑定微信 1-绑定 0-未绑")
    private Integer subscribe;

    @ApiModelProperty("小程序openId")
    private String miniOpenId;

    @ApiModelProperty("是否已读关注页 0:未读 1:已读")
    private Integer readFollowPage;

    @ApiModelProperty("患者是否绑定医生:1-绑定 0-未绑")
    private Integer bindDoctor;

    @ApiModelProperty("身份证号")
    private String card;

    @ApiModelProperty("关联项目信息")
    private List<ActivityJoinResponse> activityInfos;

    /**
     * 最后一次切换的医生的ucUserId
     */
    private Long lastUseDoctor;



    public String getRealName() {
        return name;
    }
}
