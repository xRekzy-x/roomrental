package com.hung.roomrental.controller;

import com.hung.roomrental.entity.Account;
import com.hung.roomrental.entity.Role;
import com.hung.roomrental.entity.Room;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountRepository accountRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    @Cacheable("accounts")
    public List<Account> getAllAccounts() {
        return accountRepo.findAll();
    }

    @PostMapping
    @CacheEvict(value = "accounts", allEntries = true)
    public ResponseEntity<?> createAccount(@RequestBody Map<String, Object> payload) {
        String username = (String) payload.get("username");
        String password = (String) payload.get("password");
        String roleStr = (String) payload.get("role");
        String roomNumber = (String) payload.get("roomNumber");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("TÃªn Ä‘Äƒng nháº­p vÃ  máº­t kháº©u khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng.");
        }

        Account newAccount = new Account();
        newAccount.setUsername(username.trim());
        newAccount.setPassword(passwordEncoder.encode(password));
        newAccount.setRole(Role.valueOf(roleStr));

        if (roomNumber != null && !roomNumber.isBlank()) {
            Room r = roomRepo.findById(roomNumber.trim()).orElse(null);
            if (r == null) {
                return ResponseEntity.badRequest().body("PhÃ²ng " + roomNumber + " khÃ´ng tá»“n táº¡i!");
            }
            newAccount.setRoom(r);
            newAccount.setRoomNumber(r.getRoomNumber());
        } else {
            newAccount.setRoom(null);
        }

        return ResponseEntity.ok(accountRepo.save(newAccount));
    }

    @DeleteMapping("/{id}")
    @CacheEvict(value = "accounts", allEntries = true)
    public ResponseEntity<?> deleteAccount(@PathVariable Long id) {
        return accountRepo.findById(id).map(acc -> {
            accountRepo.delete(acc);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @CacheEvict(value = "accounts", allEntries = true)
    public ResponseEntity<?> updateAccount(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {

        return accountRepo.findById(id).map(acc -> {
            acc.setUsername(((String) payload.get("username")).trim());

            String password = (String) payload.get("password");
            if (password != null && !password.isBlank()) {
                acc.setPassword(passwordEncoder.encode(password));
            }

            acc.setRole(Role.valueOf((String) payload.get("role")));

            String roomNumber = (String) payload.get("roomNumber");
            if (roomNumber != null && !roomNumber.isBlank()) {
                Room r = roomRepo.findById(roomNumber.trim()).orElse(null);
                if (r == null) {
                    return ResponseEntity.badRequest().body("PhÃ²ng " + roomNumber + " khÃ´ng tá»“n táº¡i!");
                }
                acc.setRoom(r);
                acc.setRoomNumber(r.getRoomNumber());
            } else {
                acc.setRoom(null);
                acc.setRoomNumber(null);
            }

            return ResponseEntity.ok(accountRepo.save(acc));
        }).orElse(ResponseEntity.notFound().build());
    }
}