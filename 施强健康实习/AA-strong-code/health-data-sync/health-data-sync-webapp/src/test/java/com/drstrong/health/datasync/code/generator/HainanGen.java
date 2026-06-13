package com.drstrong.health.datasync.code.generator;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.generator.config.PackageConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class HainanGen extends HainanAb{
    @BeforeEach
    public void before() {
        super.init();
    }

    protected void initDataSourceConfig() {
        dataSourceConfig.setDbType(DbType.MYSQL);
        dataSourceConfig.setDriverName("com.mysql.cj.jdbc.Driver");
        //TODO 替换为对应的数据库连接地址
        // dataSourceConfig.setUrl("jdbc:mysql://192.168.21.3:3306/ehp?useSSL=false");
        dataSourceConfig.setUrl("jdbc:mysql://192.168.21.215:3306/hainan_ehp_test1?useSSL=false");
        dataSourceConfig.setUsername("strongEhp");
        dataSourceConfig.setPassword("WgqciKVG");
    }

    @Test
    @DisplayName("HAINAN_EHP")
    public void HAINAN_EHP() {
        //TODO 替换为真实的表名
        String[] tables = {"dr_record_relation"};
        PackageConfig pc = new PackageConfig();
        pc.setParent("");

        //TODO 替换 <Module2> 为真实的模块名
        pc.setController("com.drstrong.health.datasync.controller.hainanehp");
        pc.setEntity("com.drstrong.health.datasync.model.hainanehp.entity");
        pc.setService("com.drstrong.health.datasync.service.hainanehp");
        pc.setServiceImpl("com.drstrong.health.datasync.service.hainanehp.impl");
        pc.setMapper("com.drstrong.health.datasync.dao.mybatis.hainanehp");
        //TODO 替换为真实的表前缀
        String[] tablePrefix = {""};

        generate(pc, tablePrefix, tables);
    }

}
