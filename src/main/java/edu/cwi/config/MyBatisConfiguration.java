
package edu.cwi.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import edu.cwi.mappers.OrderItemMapper;
import edu.cwi.mappers.OrderMapper;
import edu.cwi.mappers.UserMapper;

public class MyBatisConfiguration {

    private static SqlSessionFactory sqlSessionFactory;

    static {

        HikariConfig hikariConfig = new HikariConfig();

        hikariConfig.setJdbcUrl("jdbc:mysql://localhost:3306/online_orders");
        hikariConfig.setUsername("root");
        hikariConfig.setPassword("password");

        HikariDataSource dataSource = new HikariDataSource(hikariConfig);

        Environment environment = new Environment(
            "development",
            new JdbcTransactionFactory(),
            dataSource
        );

        Configuration configuration = new Configuration(environment);

        configuration.addMapper(UserMapper.class);
        configuration.addMapper(OrderMapper.class);
        configuration.addMapper(OrderItemMapper.class);

        sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);

    }

    public static SqlSessionFactory getSqlSessionFactory() {
        return sqlSessionFactory;
    }
}
