package com.hung.roomrental.repository;

import com.hung.roomrental.entity.account;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface accountRepository extends JpaRepository<account, Long> {

    @Override
    @EntityGraph(attributePaths = {"room"})
    List<account> findAll();

    @Override
    @EntityGraph(attributePaths = {"room"})
    Optional<account> findById(Long id);

    Optional<account> findByUsername(String username);

    Optional<account> findByRoomRoomNumber(String roomNumber);
}