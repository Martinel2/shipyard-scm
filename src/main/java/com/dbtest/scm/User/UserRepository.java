package com.dbtest.scm.User;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UserDto findByEmail(String email) {
        String sql = "SELECT id, name, email, role, shipyard_id, supplier_id, affiliation_type AS affiliation FROM \"User\" WHERE email = ?";
        try {
            // "User"는 예약어라 따옴표 필수
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(UserDto.class), email);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
