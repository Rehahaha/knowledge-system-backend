package com.knowledge_system.knowledge_system_backend.mapper;



import com.knowledge_system.knowledge_system_backend.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper // 关键！告诉MyBatis这是一个Mapper接口，Spring Boot启动时会扫描并创建其实现
public interface UserMapper {

    // 根据用户名查询用户（用于登录验证）
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    // 根据邮箱查询用户
    @Select("SELECT * FROM user WHERE email = #{email}")
    User findByEmail(@Param("email") String email);

    // 根据ID查询用户
    @Select("SELECT * FROM user WHERE id = #{userId}")
    User findById(@Param("userId") Long userId);

    // 插入新用户（用于注册）
    @Insert("INSERT INTO user (username, password_hash, email, avatar, create_time) " +
            "VALUES (#{username}, #{passwordHash}, #{email}, #{avatar}, #{createTime})")

    @Options(useGeneratedKeys = true, keyProperty = "id")  // 添加这行！
    int insert(User user);// 修改返回类型为int

}