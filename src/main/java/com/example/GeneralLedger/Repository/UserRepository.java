package com.example.GeneralLedger.Repository;

import com.example.GeneralLedger.Model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Users , Integer> {
    Optional<Users> findByUserName(String userName);
}
