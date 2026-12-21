package com.nabob.db;

import java.util.Collections;

import org.apache.ibatis.type.JdbcType;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.TemplateType;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;

public class MyBatisPlusGennerator {
    public static void main(String[] args) {
        String username = "root";
        String password = "12345678";
        String driverName = "com.mysql.cj.jdbc.Driver";
        String url = "jdbc:mysql://localhost:3306/llm_cloud?useSSL=false&serverTimezone=UTC";
        String packageName = "com.nabob.entity";

        String[] tables = {"account", "account_file", "file_chunk", "file_suffix", "file_type", "share", "share_file", "storage"};
        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> {
                    builder.author("guotingjie")
                            .commentDate("yyyy-MM-dd")
                            .enableSpringdoc()
                            .disableOpenDir() // 禁止打开输出目录
                            .dateType(DateType.ONLY_DATE) // 定义生成的实体类日期类型为仅日期
                            .outputDir(System.getProperty("user.dir") + "/src/main/java");
                })
                .packageConfig(builder -> {
                    builder.parent(packageName)
                            .entity("entity")
                            .mapper("mapper")
                            .pathInfo(Collections.singletonMap(OutputFile.xml, System.getProperty("user.dir") + "/src/main/resources/mapper/mapper.xml"));
                })
                .dataSourceConfig(builder -> {
                    builder.typeConvertHandler((globalConfig, typeRegister, metaInfo) -> {
                        if (JdbcType.TINYINT == metaInfo.getJdbcType()) {
                            return DbColumnType.BOOLEAN;
                        }
                        return typeRegister.getColumnType(metaInfo);
                    });
                })
                .strategyConfig(builder -> {
                    builder.addInclude(tables)      // 设置要生成的表名
                            .entityBuilder()        // 开启实体类生成
                            .enableFileOverride()   // 开启文件覆盖
                            .idType(IdType.ASSIGN_ID) // 主键类型为自动递增
                            .enableLombok()          // 开启Lombok注解
                            .logicDeleteColumnName("del") // 逻辑删除字段名
                            .enableTableFieldAnnotation() // 开启表字段注解
                            .formatFileName("%sDO") // 实体类文件名格式 
                            .controllerBuilder().disable() // 禁用控制器生成
                            .serviceBuilder().disable() // 禁用服务层生成
                            .mapperBuilder() // 开启Mapper生成
                            .enableFileOverride() // 开启文件覆盖
                            .formatMapperFileName("%sMapper")
                            .superClass(BaseMapper.class) // 父类为BaseMapper
                            .enableBaseResultMap() // 开启基础结果映射
                            .enableBaseColumnList() // 开启基础列列表
                            .formatXmlFileName("%sMapper");
                })
                .templateConfig(builder -> {
                    builder.disable(TemplateType.CONTROLLER, TemplateType.SERVICE, TemplateType.MAPPER, TemplateType.SERVICE, TemplateType.SERVICE_IMPL);
                }) 
                .execute();
    }
}
