package com.jesper.seckill.redis;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Redis 配置类
 * 通过 @ConfigurationProperties 注解从 application.properties 中读取以 "redis" 为前缀的配置项，
 * 自动映射为对应的字段，供 RedisPoolFactory 等组件使用以创建 Redis 连接池。
 */

@Component  // 将该类注册为 Spring 容器中的 Bean
@ConfigurationProperties(prefix = "redis")  // 绑定配置文件中 redis.* 前缀的属性
public class RedisConfig {
    /** Redis 服务器主机地址 */
    private String host;
    /** Redis 服务器端口号 */
    private int port;
    /** 连接超时时间（秒） */
    private int timeout;
    /** Redis 连接密码 */
    private String password;
    /** 连接池最大连接数 */
    private int poolMaxTotal;
    /** 连接池最大空闲连接数 */
    private int poolMaxIdle;
    /** 连接池获取连接的最大等待时间（秒） */
    private int poolMaxWait;

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getPoolMaxTotal() {
        return poolMaxTotal;
    }

    public void setPoolMaxTotal(int poolMaxTotal) {
        this.poolMaxTotal = poolMaxTotal;
    }

    public int getPoolMaxIdle() {
        return poolMaxIdle;
    }

    public void setPoolMaxIdle(int poolMaxIdle) {
        this.poolMaxIdle = poolMaxIdle;
    }

    public int getPoolMaxWait() {
        return poolMaxWait;
    }

    public void setPoolMaxWait(int poolMaxWait) {
        this.poolMaxWait = poolMaxWait;
    }
}
