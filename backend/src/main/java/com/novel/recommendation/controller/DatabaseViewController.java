package com.novel.recommendation.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据库查看控制器
 * 用于查看数据库中的用户和小说数据
 */
@RestController
@RequestMapping("/api/database")
@CrossOrigin(origins = "*")
public class DatabaseViewController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有数据库信息
     */
    @GetMapping("/view-all")
    public ResponseEntity<Map<String, Object>> viewAllDatabase() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查看数据库中实际存在的表
            result.put("tables", getActualDatabaseTables());
            
            // 查看用户表
            result.put("userTable", getUserTableInfo());
            
            // 查看小说表
            result.put("novelTable", getNovelTableInfo());
            
            // 查看收藏表
            result.put("favoriteTable", getFavoriteTableInfo());
            
            result.put("success", true);
            return new ResponseEntity<>(result, HttpStatus.OK);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "数据库操作失败: " + e.getMessage());
            result.put("errorDetails", e.toString());
            return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 获取数据库中实际存在的表
     */
    @GetMapping("/tables")
    public ResponseEntity<Map<String, Object>> getDatabaseTables() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查看数据库中实际存在的表
            String sql = "SHOW TABLES";
            List<Map<String, Object>> tables = jdbcTemplate.queryForList(sql);
            
            // 提取表名
            List<String> tableNames = new ArrayList<>();
            for (Map<String, Object> table : tables) {
                // MySQL返回的键名是 TABLE_NAME 或类似的，具体取决于数据库
                for (Map.Entry<String, Object> entry : table.entrySet()) {
                    tableNames.add(entry.getValue().toString());
                }
            }
            
            result.put("tables", tableNames);
            result.put("success", true);
            return new ResponseEntity<>(result, HttpStatus.OK);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取表信息失败: " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 获取数据库中实际存在的表（内部方法）
     */
    private List<String> getActualDatabaseTables() {
        List<String> tableNames = new ArrayList<>();
        
        try {
            // 查看数据库中实际存在的表
            String sql = "SHOW TABLES";
            List<Map<String, Object>> tables = jdbcTemplate.queryForList(sql);
            
            // 提取表名
            for (Map<String, Object> table : tables) {
                for (Map.Entry<String, Object> entry : table.entrySet()) {
                    tableNames.add(entry.getValue().toString());
                }
            }
        } catch (Exception e) {
            // 忽略错误
        }
        
        return tableNames;
    }

    /**
     * 获取用户表信息
     */
    private Map<String, Object> getUserTableInfo() {
        Map<String, Object> userTableInfo = new HashMap<>();
        
        try {
            // 使用正确的用户表名 users
            String userTable = "users";
            
            // 获取用户表结构
            List<Map<String, Object>> columns = jdbcTemplate.queryForList("DESCRIBE " + userTable);
            userTableInfo.put("columns", columns);
            
            // 获取所有用户
            List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT * FROM " + userTable);
            userTableInfo.put("users", users);
            userTableInfo.put("userCount", users.size());
            userTableInfo.put("tableName", userTable);
            
            // 获取测试用户102
            List<Map<String, Object>> testUser = jdbcTemplate.queryForList("SELECT * FROM " + userTable + " WHERE id = 102");
            userTableInfo.put("testUser102", testUser.isEmpty() ? null : testUser.get(0));
            userTableInfo.put("success", true);
        } catch (Exception e) {
            userTableInfo.put("success", false);
            userTableInfo.put("error", "用户表操作失败: " + e.getMessage());
        }
        
        return userTableInfo;
    }

    /**
     * 获取小说表信息
     */
    private Map<String, Object> getNovelTableInfo() {
        Map<String, Object> novelTableInfo = new HashMap<>();
        
        try {
            // 使用正确的小说表名 novels
            String novelTable = "novels";
            
            // 获取小说表结构
            List<Map<String, Object>> columns = jdbcTemplate.queryForList("DESCRIBE " + novelTable);
            novelTableInfo.put("columns", columns);
            
            // 获取小说数量
            Integer novelCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + novelTable, Integer.class);
            novelTableInfo.put("novelCount", novelCount);
            novelTableInfo.put("tableName", novelTable);
            
            // 获取前5本小说
            List<Map<String, Object>> topNovels = jdbcTemplate.queryForList("SELECT * FROM " + novelTable + " LIMIT 5");
            novelTableInfo.put("topNovels", topNovels);
            novelTableInfo.put("success", true);
        } catch (Exception e) {
            novelTableInfo.put("success", false);
            novelTableInfo.put("error", "小说表操作失败: " + e.getMessage());
        }
        
        return novelTableInfo;
    }

    /**
     * 获取收藏表信息
     */
    private Map<String, Object> getFavoriteTableInfo() {
        Map<String, Object> favoriteTableInfo = new HashMap<>();
        
        try {
            // 使用正确的收藏表名 user_favorites
            String favoriteTable = "user_favorites";
            
            // 获取收藏表结构
            List<Map<String, Object>> columns = jdbcTemplate.queryForList("DESCRIBE " + favoriteTable);
            favoriteTableInfo.put("columns", columns);
            favoriteTableInfo.put("tableName", favoriteTable);
            
            // 获取测试用户102的收藏
            List<Map<String, Object>> favorites = jdbcTemplate.queryForList("SELECT * FROM " + favoriteTable + " WHERE user_id = 102");
            
            favoriteTableInfo.put("favorites", favorites);
            favoriteTableInfo.put("favoriteCount", favorites.size());
            favoriteTableInfo.put("success", true);
        } catch (Exception e) {
            favoriteTableInfo.put("success", false);
            favoriteTableInfo.put("error", "收藏表操作失败: " + e.getMessage());
        }
        
        return favoriteTableInfo;
    }
}
