package com.hung.roomrental.repository;

import com.hung.roomrental.entity.Account;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    @Override
    @EntityGraph(attributePaths = {"room"})
    List<Account> findAll();

    @Override
    @EntityGraph(attributePaths = {"room"})
    Optional<Account> findById(Long id);

    Optional<Account> findByUsername(String username);

    Optional<Account> findByRoomRoomNumber(String roomNumber);
}