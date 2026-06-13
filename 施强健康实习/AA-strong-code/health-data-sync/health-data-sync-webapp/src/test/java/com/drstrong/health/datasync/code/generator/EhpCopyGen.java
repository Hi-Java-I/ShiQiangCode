package com.drstrong.health.datasync.code.generator;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.generator.config.PackageConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class EhpCopyGen extends EhpCopyAb{
    @BeforeEach
    public void before() {
        super.init();
    }

    protected void initDataSourceConfig() {
        dataSourceConfig.setDbType(DbType.MYSQL);
        dataSourceConfig.setDriverName("com.mysql.cj.jdbc.Driver");
        //TODO 替换为对应的数据库连接地址
        // dataSourceConfig.setUrl("jdbc:mysql://192.168.21.3:3306/ehp?useSSL=false");
        dataSourceConfig.setUrl("jdbc:mysql://192.168.21.215:3306/hainan_ehp_copy_test1?useSSL=false");
        dataSourceConfig.setUsername("strongEhp");
        dataSourceConfig.setPassword("WgqciKVG");
    }

    @Test
    @DisplayName("HAINAN_EHP")
    public void HAINAN_EHP() {
        //TODO 替换为真实的表名
        String[] tables = {"dr_login","doctor","cms_city","cure_consult","dr_medication_recom","dr_medication_recom_detail","dr_medication_recom_info","dr_patient_remarkname","dr_record_relation","patient","p_classification","p_medicine","p_product","p_sku","recom_audit_log","recomm_prescription"};
        PackageConfig pc = new PackageConfig();
        pc.setParent("");

        //TODO 替换 <Module2> 为真实的模块名
        pc.setController("com.drstrong.health.datasync.controller.hainancopy");
        pc.setEntity("com.drstrong.health.datasync.model.hainancopy.entity");
        pc.setService("com.drstrong.health.datasync.service.hainancopy");
        pc.setServiceImpl("com.drstrong.health.datasync.service.hainancopy.impl");
        pc.setMapper("com.drstrong.health.datasync.dao.mybatis.hainancopy");
        //TODO 替换为真实的表前缀
        String[] tablePrefix = {""};

        generate(pc, tablePrefix, tables);
    }

}
