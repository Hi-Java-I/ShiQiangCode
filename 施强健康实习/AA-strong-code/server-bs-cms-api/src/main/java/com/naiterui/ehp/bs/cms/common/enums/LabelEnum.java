package com.naiterui.ehp.bs.cms.common.enums;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.*;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/1/18
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LabelEnum {

    public enum LabelTableTypeEnum {
        DL_DOCTOR_SALES("dl_doctor_sales"),
        DL_INACTIVE_DOCTOR("dl_inactive_doctor"),
        DL_NEED_RECALL_DOCTOR("dl_need_recall_doctor"),
        DL_DOCTOR_UNIT_PRICE("dl_doctor_unit_price"),
        DL_DOCTOR_CON_RATE("dl_doctor_con_rate")
        ;

        private String tableNameType;

        LabelTableTypeEnum(String tableNameType) {
            this.tableNameType = tableNameType;
        }

        private static Map<String, LabelTableTypeEnum> tableNameLabelTableMap;

        static {
            tableNameLabelTableMap = Arrays.asList(values()).stream().collect(Collectors.toMap(LabelTableTypeEnum::getTableNameType, UnaryOperator.identity()));
        }

        public static Optional<LabelTableTypeEnum> getEnumByTableNameType(String tableNameType){
            return Optional.ofNullable(tableNameLabelTableMap.get(tableNameType));
        }

        public String getTableNameType() {
            return tableNameType;
        }
    }
    
    public enum LabelTypeEnum {
        TODAY("1"),
        WEEK("2"),
        MONTH("3"),
        ;

        private String labelType;

        LabelTypeEnum(String labelType) {
            this.labelType = labelType;
        }

        private static Map<String, LabelTypeEnum> labelTypeMap;

        static {
            labelTypeMap = Arrays.asList(values()).stream().collect(Collectors.toMap(LabelTypeEnum::getLabelType, UnaryOperator.identity()));
        }

        public static Optional<LabelTypeEnum> getEnumByLabelType(String labelType){
            return Optional.ofNullable(labelTypeMap.get(labelType));
        }

        public String getLabelType() {
            return labelType;
        }
    }

    public enum LabelIDEnum {
        /**
         * XX年X月尾部医生
         */
        TAIL_DOCTOR("1"),
        /**
         * XX年X月腰部医生
         */
        WAIST_DOCTOR("2"),
        /**
         * XX年X月头部医生
         */
        HEAD_DOCTOR("3"),
        /**
         * XX年X月名医
         */
        FAMOUS_DOCTOR("4"),
        /**
         * 不活跃医生
         */
        INACTIVE_DOCTOR("5"),
        /**
         * 需召回医生
         */
        RECALL_DOCTOR("6"),
        /**
         * 枪手医生
         */
        GUNNER_DOCTOR("7"),
        /**
         * 跑方率高医生
         */
        RUNNING_RATE_DOCTOR("8"),

        ;

        private String labelID;

        LabelIDEnum(String labelID) {
            this.labelID = labelID;
        }

        private static Map<String, LabelIDEnum> labelIDEnumMap;

        static {
            labelIDEnumMap = Arrays.asList(values()).stream().collect(Collectors.toMap(LabelIDEnum::getLabelID, UnaryOperator.identity()));
        }

        public static Optional<LabelIDEnum> getEnumByLabelID(String labelID){
            return Optional.ofNullable(labelIDEnumMap.get(labelID));
        }

        public String getLabelID() {
            return labelID;
        }

    }

    public enum DoctorLabelEnum {

        // 1.尾部医生,2.腰部医生,3.头部医生,4.名医,5.不活跃医生,6.需召回医生,7.枪手医生,9.跑方率高医生
        TAIL(1, "0", "尾部医生", "销售额低于1万的医生"),
        WAIST(2, "10000", "腰部医生", "销售额在1-5万的医生"),
        HEAD(3, "50000", "头部医生", "销售额在5-10万的医生"),
        FAMOUS(4, "100000", "名医", "销售额在10万医生的医生"),
        INACTIVE(5, "", "不活跃医生", "15天内没有新增患者和新增服务的医生"),
        RECALL(6, "", "需召回医生", "超过30天没有新增服务的医生生"),
        GUNNER(7, "", "枪手医生", "上个月客单价≥2000的医生"),
        CONVERSION(8,"","跑方率高医生","上个月转化率低于30%的医生")
        ;

        private int code;
        private String amount;
        private String name;
        private String msg;

        DoctorLabelEnum(int code, String amount, String name, String msg) {
            this.code = code;
            this.amount = amount;
            this.name = name;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getAmount() {
            return amount;
        }

        public String getName() {
            return name;
        }

        public String getMsg() {
            return msg;
        }

        /**
         * 根据code获取枚举
         *
         * @param index
         * @return
         */
        public static DoctorLabelEnum getTitleEnumByCode(int index) {
            DoctorLabelEnum[] totalEnums = DoctorLabelEnum.class.getEnumConstants();
            for (DoctorLabelEnum doctorLabelEnum : totalEnums) {
                if (doctorLabelEnum.getCode() == index) {
                    return doctorLabelEnum;
                }
            }
            return null;
        }

        /**
         * 返回尾部/腰部/头部/名医医生 标签模板
         * @return
         */
        public static List<Integer> getSalesEnum(){
            List<Integer> labelTemplates = new ArrayList<>();
            DoctorLabelEnum[] totalEnums = DoctorLabelEnum.class.getEnumConstants();
            for (DoctorLabelEnum doctorLabelEnum : totalEnums) {
                if (doctorLabelEnum.getCode() <= 4) {
                    labelTemplates.add(doctorLabelEnum.getCode());
                }
            }
            return labelTemplates;
        }
    }
}
