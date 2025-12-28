package com.example.GeneralLedger.Service;

import com.example.GeneralLedger.DTO.Company.Create;
import com.example.GeneralLedger.Enum.Role;
import com.example.GeneralLedger.Model.Company;
import com.example.GeneralLedger.Model.Users;
import com.example.GeneralLedger.Repository.CompanyRepository;
import com.example.GeneralLedger.Repository.UserRepository;
import liquibase.integration.spring.SpringLiquibase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final DataSource dataSource;
    private final UserRepository userRepo;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);
    public Company createCompany(String companyName , Create req) {

        if (companyRepository.existsByName(companyName)) {
            throw new IllegalArgumentException("Company already exists");
        }

        String schemaName = toSchemaName(companyName);

        try {
            createSchema(schemaName);

            runLiquibaseForTenant(schemaName);

            Company company = new Company();
            company.setName(companyName);
            company.setSchemaName(schemaName);

            return companyRepository.save(company);

        } catch (Exception ex) {
            dropSchemaSafe(schemaName);

            throw new RuntimeException("Company creation failed: " + ex.getMessage(), ex);
        }
    }

    private String toSchemaName(String name) {
        return name.toLowerCase().replaceAll("\\s+", "_") + "_schema";
    }

    private void createSchema(String schemaName) {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE SCHEMA IF NOT EXISTS " + schemaName);

        } catch (SQLException e) {
            throw new RuntimeException("Cannot create schema: " + schemaName, e);
        }
    }

    private void runLiquibaseForTenant(String schemaName) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:db/changelog/DB_updation/standardTable.xml");
        liquibase.setDefaultSchema(schemaName);
        liquibase.setLiquibaseSchema(schemaName);

        try {
            liquibase.afterPropertiesSet();
        } catch (Exception e) {
            throw new RuntimeException("Liquibase migration failed for schema: " + schemaName, e);
        }
    }

    private void dropSchemaSafe(String schemaName) {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("DROP SCHEMA IF EXISTS " + schemaName + " CASCADE");

        } catch (SQLException e) {
            //
        }
    }


    public Users createUser(Create req,Company company) {
        Users owner = new Users();
        owner.setUserName(req.getOwnerUsername());
        owner.setPassword(passwordEncoder.encode(req.getOwnerPassword()));
        owner.setRole(Role.COMPANYADMIN); // or ADMIN
        owner.setCompany(company);
        owner.setFirstName( "");
        owner.setLastName(" ");
        userRepo.save(owner);
        return  owner;
    }

}
