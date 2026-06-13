package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 病人基础信息-培培
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("patient")
@SourceTable(Patient.class)
public class HaiNanCopyPatient extends Model<HaiNanCopyPatient> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 用户id
     */
    private Long partyUserId;

    /**
     * 用户微信openId
     */
    private String openId;

    private String unionId;

    /**
     * app用户微信openId
     */
    private String appOpenId;

    /**
     * 七乐康b2c用户id
     */
    private Long qlkId;

    /**
     * 真实姓名
     */
    private String name;

    /**
     * 认证状态 0：未认证；1：已认证
     */
    private Integer status;

    /**
     * 性别  0女1男
     */
    private Integer gender;

    /**
     * 龄年
     */
    private Integer age;

    /**
     * 城市信息
     */
    private Integer cityId;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 患者已登陆token
     */
    private String token;

    /**
     * 身高
     */
    private Integer height;

    /**
     * 体重
     */
    private Integer weight;

    /**
     * 注册时间
     */
    private Date createdAt;

    /**
     * 头像地址
     */
    private String headUrl;

    /**
     * 账户状态0:正常，1:禁用
     */
    private Integer accountStatus;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 婚姻状况：0未婚；1已婚
     */
    private Integer maritalStatus;

    /**
     * 推广来源，第一个推荐患者关注公众号的医生，如果患者是自己搜索关注则无此记录
     */
    private Long recomDoctor;

    /**
     * 旧数据表id，倒数据用
     */
    private Integer oldId;

    /**
     * 患者标签类型，0：默认无标签；1：有效患者标签
     */
    private Integer labelType;

    /**
     * 注册来源  0：未知；1：自主注册；2：医生推荐；3：DM引流；4：咨询活动注册
     */
    private Integer registSource;

    /**
     * 取消关注 0：未知；1：未取消；2：已取消
     */
    private Integer cancel;

    /**
     * 取消关注时间
     */
    private Date cancelAt;

    /**
     * 测试帐号状态：0正式，1测试
     */
    private Integer type;

    /**
     * 首次上传病例标签。0:未上传；1:已上传
     */
    private Integer firstCaseTag;

    /**
     * 设备编号
     */
    private String deviceSn;

    /**
     * 机型
     */
    private String model;

    /**
     * 登录IP
     */
    private String ip;

    /**
     * 登录地
     */
    private String loginAddr;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 出生日期
     */
    private Date birthday;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 机构id，关联cms_record_agency表
     */
    private Integer agencyId;

    /**
     * 微信用户的unionid
     */
    private String wxUnionId;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 标记是否注册环信
     */
    private Integer flag;

    /**
     * 手机密文
     */
    private String encryptMobile;

    /**
     * 身份证密文
     */
    private String encryptIdCard;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
