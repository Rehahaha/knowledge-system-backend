package com.knowledge_system.knowledge_system_backend.mapper;


import com.knowledge_system.knowledge_system_backend.entity.Repository;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RepositoryMapper {

    @Select("SELECT * FROM repository WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Repository> findByUserId(Long userId);

    @Select("SELECT * FROM repository WHERE id = #{id}")
    Repository findById(Long id);

    @Insert("INSERT INTO repository (user_id, name, description, cover, is_public, create_time) " +
            "VALUES (#{userId}, #{name}, #{description}, #{cover}, #{isPublic}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Repository repository);

    @Update("UPDATE repository SET name=#{name}, description=#{description}, " +
            "cover=#{cover}, is_public=#{isPublic} WHERE id=#{id}")
    void update(Repository repository);

    @Delete("DELETE FROM repository WHERE id = #{id}")
    void delete(Long id);
}