package com.hnkj.campuspracticesystem.config;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// 如果下面注释掉了，这个导入也可以删掉，避免爆红
// import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        MybatisSqlSessionFactoryBean factoryBean = new MybatisSqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);

        // ================= 关键修改 =================
        // 下面这两行是导致报错的元凶！
        // 如果你没有 mapper/*.xml 文件（全注解开发），请直接注释掉它们！

        /*
        factoryBean.setMapperLocations(new PathMatchingResourcePatternResolver()
                .getResources("classpath:mapper/*.xml"));
        */

        // 如果你以后有了 XML 文件，再取消注释，并确保 src/main/resources/mapper 目录存在

        // 设置类型别名包 (可选，方便 XML 中写类名，纯注解也可以保留)
        factoryBean.setTypeAliasesPackage("com.hnkj.campuspracticesystem.entity");
        // ===========================================

        return factoryBean.getObject();
    }

    @Bean
    public SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
}