package com.naiterui.ehp.bs.cms.modules.activity.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PrescriptionViewDataVO {



    @ExcelIgnore
    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;
    @ColumnWidth(19)
    @ExcelProperty(value = "患者购买智能处方套餐名称", index = 0 )
    private String prescriptionName;
    @ColumnWidth(19)
    @ExcelProperty(value = "诊断", index = 1 )
    private String diagnosisList;
    @ColumnWidth(12)
    @ExcelProperty(value = "患者购买套餐时间", index = 2)
    private String purchaseTime;
    @ColumnWidth(12)
    @ExcelProperty(value = "BD账号", index = 3)
    private String erpId;
    @ColumnWidth(12)
    @ExcelProperty(value = "BD姓名", index = 4)
    private String trueName;
    @ColumnWidth(12)
    @ExcelProperty(value = "BD所属部门", index = 5)
    private String dptName;
    @ColumnWidth(12)
    @ExcelProperty(value = "大区", index = 6)
    private String majorAreaName;
    @ExcelIgnore
    @ApiModelProperty(value = "活动类型")
    private Integer activityType;
    @ColumnWidth(10)
    @ExcelProperty(value = "医生姓名", index = 7)
    private String doctorName;
    @ColumnWidth(10)
    @ExcelProperty(value = "医生ID", index = 8)
    private Long doctorId;
    @ColumnWidth(10)
    @ExcelProperty(value = "患者姓名", index = 9)
    private String patientName;
    @ColumnWidth(10)
    @ExcelProperty(value = "患者ID", index = 10)
    private Long patientId;
    @ColumnWidth(10)
    @ExcelProperty(value = "治疗状态", index = 11)
    private String cureStatus;
    @ColumnWidth(10)
    @ExcelProperty(value = "结算状态", index = 12)
    private String accountStatus;

    @ColumnWidth(10)
    @ExcelProperty(value = "活动状态", index = 13)
    private String activityStatus;

    @ColumnWidth(10)
    @ExcelProperty(value = "入组状态", index = 14)
    private String groupStatus;

    @ColumnWidth(10)
    @ExcelProperty(value = "患者年龄", index = 15)
    private Integer age;

    @ColumnWidth(10)
    @ExcelProperty(value = "患者提交量表名称", index = 16)
    private String surveyName;
    @ColumnWidth(10)
    @ExcelProperty(value = "患者提交量表时间", index = 17)
    private String writingAt;

    @ColumnWidth(10)
    @ExcelProperty(value = "患者提交量表总分", index = 18)
    private String surveyScore;
    @ColumnWidth(10)
    @ExcelProperty(value = "检查单地址", index = 19)
    private String urls;
    @ColumnWidth(10)
    @ExcelProperty(value = "患者提交检查单时间", index = 20)
    private String uploadTime;

    @ColumnWidth(15)
    @ExcelProperty(value = "前列腺炎相关检查单", index = 21 )
    private String checkNameOne;
    @ColumnWidth(30)
    @ExcelProperty(value = "前列腺炎相关检查单值", index = 22 )
    private String valueDetailUnitOne;
    @ColumnWidth(15)
    @ExcelProperty(value = "泌尿系结石相关检查单", index = 23 )
    private String checkNameTwo;
    @ColumnWidth(30)
    @ExcelProperty(value = "泌尿系结石相关检查单值", index = 24 )
    private String valueDetailUnitTwo;
    @ColumnWidth(15)
    @ExcelProperty(value = "不育症相关检查单", index = 25 )
    private String checkNameThree;
    @ColumnWidth(30)
    @ExcelProperty(value = "不育症相关检查单值", index = 26 )
    private String valueDetailUnitThree;
    @ColumnWidth(15)
    @ExcelProperty(value = "女性不孕相关检查单", index = 27 )
    private String checkNameFour;
    @ColumnWidth(30)
    @ExcelProperty(value = "女性不孕相关检查单值", index = 28 )
    private String valueDetailUnitFour;
    @ColumnWidth(15)
    @ExcelProperty(value = "月经不调相关检查单", index = 29 )
    private String checkNameFive;
    @ColumnWidth(30)
    @ExcelProperty(value = "月经不调相关检查单值", index = 30 )
    private String valueDetailUnitFive;
    @ColumnWidth(15)
    @ExcelProperty(value = "子宫内膜萎缩（子宫内膜薄）相关检查单", index = 31 )
    private String checkNameSix;
    @ColumnWidth(30)
    @ExcelProperty(value = "子宫内膜萎缩（子宫内膜薄）相关检查单值", index = 32 )
    private String valueDetailUnitSix;
    @ColumnWidth(15)
    @ExcelProperty(value = "多囊卵巢综合征相关检查单", index = 33 )
    private String checkNameSeven;
    @ColumnWidth(30)
    @ExcelProperty(value = "多囊卵巢综合征相关检查单值", index = 34 )
    private String valueDetailUnitSeven;
    @ColumnWidth(15)
    @ExcelProperty(value = "阴道炎相关检查单", index = 35 )
    private String checkNameEight;
    @ColumnWidth(30)
    @ExcelProperty(value = "阴道炎相关检查单值", index = 36 )
    private String valueDetailUnitEight;
    @ColumnWidth(15)
    @ExcelProperty(value = "卵巢早衰相关检查单", index = 37 )
    private String checkNameNine;
    @ColumnWidth(30)
    @ExcelProperty(value = "卵巢早衰相关检查单值", index = 38 )
    private String valueDetailUnitNine;
}
