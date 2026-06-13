package com.naiterui.ehp.bs.cms.modules.baseSales.constants;

import java.math.BigDecimal;

/**
 * @author liping
 * @since 2023/2/14
 */
public class BaseSalesConstant {

    /**
     * 异常
     */
    public static final String NOT_ACCORDING_TO_TEMPLATE_EXCRPTION = "请按模板填写";
    public static final String NO_DATA_EXCRPTION = "至少上传1条数据";
    public static final String TOO_MANY_DATA_EXCRPTION = "最多只能上传2000条数据";
    public static final String ERP_INTERFACE_ERROR_EXCRPTION = "调用ERP接口失败";
    public static final String INCORRECT_ERP_EXCRPTION = "请输入正确的ERP编号";
    public static final String INPORT_EXCRPTION = "导入失败请稍后再试或联系管理员";
    public static final String PART_DATA_CHECK_EXCRPTION = "有部分校验失败，请重新导入";

    /**
     * 基础销售额类型：0-个人，1-部门
     */
    public static final Integer BASE_SALES_TYPE_PERSONAL = 0;
    public static final Integer BASE_SALES_TYPE_DEPT = 1;

    /**
     * 校验结果标识 0-失败，1-成功
     */
    public static final Integer CHECK_TYPE_FAIL = 0;
    public static final Integer CHECK_TYPE_SUCCESS = 1;

    /**
     * 校验结果
     */
    public static final String CHECK_ERP_ERROR = "ERP编号有误";
    public static final String CHECK_ERP_REPEAT = "ERP编号重复导入";
    public static final String CHECK_ERP_DEPT_REPEAT = "当前ERP编号部门负责人数据重复导入";
    public static final String CHECK_LACK_BASE_SALES = "基础销售额缺失";
    public static final String CHECK_BASE_SALES_NOT_NUMBER = "基础销售额格式有误";
    public static final String CHECK_BASE_SALES_TOO_LONG = "基础销售额长度过长";
    public static final String CHECK_ERP_NOT_EXIST = "ERP编号不存在";
    public static final String CHECK_DEPT_ERROR = "部门编号有误";
    public static final String CHECK_DEPT_NOT_EXIST = "部门编号不存在";
    public static final String CHECK_SUCCESS = "校验成功";

    /**
     * 导入结果 0-失败，1-成功，2-未导入
     */
    public static final Integer IMPORT_TYPE_FAIL = 0;
    public static final Integer IMPORT_TYPE_SUCCESS = 1;
    public static final Integer IMPORT_TYPE_DEFAULT = 2;

    /**
     * 导入结果
     */
    public static final String IMPORT_SUCCESS = "导入成功";

    /**
     * 基础销售额变更详情
     */
    public static final String CHANGE_DETAIL = "基础销售额%s%s";
    public static final String NOT_DEAL = "未变动";
    public static final String ADD = "增加";
    public static final String REDUCE = "减少";
    public static final String COVER = "覆盖为";

    /**
     * 默认部门id为0
     */
    public static final Integer DEFAULT_DEPT_ID = 0;

    public static final BigDecimal MULTIPLY_NUM = new BigDecimal(100);

    /**
     * 未删除flag为0
     */
    public static final Integer NOT_DEL_FLAG = 0;

    /**
     * 导入销售额基础销售额最大长度
     */
    public static final Integer BASE_SALES_MAX_SIZE = 20;

}
