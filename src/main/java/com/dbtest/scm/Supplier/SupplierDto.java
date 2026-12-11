package com.dbtest.scm.Supplier;

import lombok.Data;

@Data
public class SupplierDto {
    private int id;
    private String name;
    private String country;
    private String managerName;
    private String contact;
    private String esgGrade;
}

