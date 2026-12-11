package com.dbtest.scm.Warehouse;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class WarehouseRepository {

    private final JdbcTemplate jdbcTemplate;

    public WarehouseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<WarehouseDto> findAll() {
        String sql = "SELECT id, name, location FROM Warehouse ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(WarehouseDto.class));
    }
}
