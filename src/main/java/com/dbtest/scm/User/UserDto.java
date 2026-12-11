package com.dbtest.scm.User;

import lombok.Data;

@Data
public class UserDto {
    private int id;
    private String name;
    private String email;
    private String role;
    private Integer shipyardId;
    private Integer supplierId;
    private String affiliation;
}