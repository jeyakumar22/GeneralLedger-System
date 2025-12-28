package com.example.GeneralLedger.DTO.Company;

import lombok.Data;

@Data
public class Create {
    private String name;

    private String ownerUsername;
    private String ownerEmail;
    private String ownerPassword;
}
