package com.knowledge_system.knowledge_system_backend.mapper;

import com.knowledge_system.knowledge_system_backend.entity.Document;
import com.knowledge_system.knowledge_system_backend.entity.Tag;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DocumentMapper {

    // 文档CRUD
    @Select("SELECT d.*, u1.username as creator_name, u2.username as last_editor_name " +
            "FROM document d " +
            "LEFT JOIN user u1 ON d.creator_id = u1.id " +
            "LEFT JOIN user u2 ON d.last_editor_id = u2.id " +
            "WHERE d.repo_id = #{repoId} ORDER BY d.update_time DESC")
    List<Document> findByRepoId(Long repoId);

    @Select("SELECT d.*, u1.username as creator_name, u2.username as last_editor_name " +
            "FROM document d " +
            "LEFT JOIN user u1 ON d.creator_id = u1.id " +
            "LEFT JOIN user u2 ON d.last_editor_id = u2.id " +
            "WHERE d.id = #{id}")
    Document findById(Long id);

    @Insert("INSERT INTO document (repo_id, title, content, creator_id, last_editor_id, status) " +
            "VALUES (#{repoId}, #{title}, #{content}, #{creatorId}, #{lastEditorId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Document document);

    @Update("UPDATE document SET title=#{title}, content=#{content}, " +
            "last_editor_id=#{lastEditorId}, status=#{status}, update_time=NOW() " +
            "WHERE id=#{id}")
    void update(Document document);

    @Delete("DELETE FROM document WHERE id = #{id}")
    void delete(Long id);

    // 标签相关
    @Select("SELECT t.* FROM tag t " +
            "JOIN document_tag dt ON t.id = dt.tag_id " +
            "WHERE dt.document_id = #{documentId}")
    List<Tag> findTagsByDocumentId(Long documentId);

    @Insert("INSERT INTO tag (name, color) VALUES (#{name}, #{color}) " +
            "ON DUPLICATE KEY UPDATE id=LAST_INSERT_ID(id)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertOrUpdateTag(Tag tag);

    @Insert("INSERT IGNORE INTO document_tag (document_id, tag_id) VALUES (#{docId}, #{tagId})")
    void linkTag(@Param("docId") Long docId, @Param("tagId") Long tagId);

    @Delete("DELETE FROM document_tag WHERE document_id = #{docId} AND tag_id = #{tagId}")
    void unlinkTag(@Param("docId") Long docId, @Param("tagId") Long tagId);
}