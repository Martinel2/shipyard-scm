package com.dbtest.scm.Part;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PartRepository {

    private final JdbcTemplate jdbcTemplate;

    public PartRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PartDto> findAll() {
        String sql = "SELECT id, name, spec FROM Part ORDER BY id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(PartDto.class));
    }
}
