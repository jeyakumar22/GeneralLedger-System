package com.example.GeneralLedger.Controller;


import com.example.GeneralLedger.DTO.Company.Create;
import com.example.GeneralLedger.Model.Company;
import com.example.GeneralLedger.Model.Users;
import com.example.GeneralLedger.Service.CompanyService;
import com.example.GeneralLedger.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/company")
public class CompanyController {


    private final CompanyService companyService;


    public CompanyController(CompanyService companyService, UserService userService) {
        this.companyService = companyService;
    }

   /* @PostMapping("/create-company")
    public ResponseEntity<Company> createCompany(@RequestBody Create request) {
        Company company = companyService.createCompany(request.getName(),request );
        return ResponseEntity.ok(company);
    }*/
    @PostMapping("/create-company")
    public ResponseEntity<?> createCompany(@RequestBody Create req) {
        try {
            Company company = companyService.createCompany(req.getName(), req);
            Users user = companyService.createUser(req,company);

            return ResponseEntity.ok(user);
        } catch (Exception ex) {
            ex.printStackTrace();  // <-- full stack trace printed to console
            Throwable root = ex;
            while (root.getCause() != null) root = root.getCause();
            System.out.println("Root cause: " + root);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + root.getMessage());
        }
    }

}
