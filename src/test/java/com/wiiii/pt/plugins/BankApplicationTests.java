package com.wiiii.pt.plugins;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BankApplicationTests {

    @Test
    void contextLoads() {
//        // 使用 FastAutoGenerator 快速配置代码生成器
//        FastAutoGenerator.create("jdbc:mysql://localhost:3306/bank?serverTimezone=GMT%2B8", "root", "root1234")
//                .globalConfig(builder -> {
//                    builder.author("Dope") // 设置作者
//                            .outputDir(System.getProperty("user.dir") + "/src/main/java"); // 输出目录
//                })
//                .packageConfig(builder -> {
//                    builder.parent("com.pt.bank") // 设置父包名
//                            .entity("entity") // 设置实体类包名
//                            .mapper("mapper") // 设置 Mapper 接口包名
//                            .service("service") // 设置 Service 接口包名
//                            .serviceImpl("service.impl") // 设置 Service 实现类包名
//                            .xml("mapper"); // 设置 Mapper XML 文件包名
//                })
//                .strategyConfig(builder -> {
//                    builder.addInclude("t_bank_month_interest") // 设置需要生成的表名
//                            .addTablePrefix("t_")
//                            .entityBuilder()
//                            .enableLombok() // 启用 Lombok
//                            .enableChainModel() // 启用链式模型
//                            .enableTableFieldAnnotation() // 启用字段注解
//                            .controllerBuilder()
//                            .enableRestStyle(); // 启用 REST 风格
//                })
//                .templateEngine(new FreemarkerTemplateEngine()) // 使用 Freemarker 模板引擎
//                .execute(); // 执行生成
    }

}
