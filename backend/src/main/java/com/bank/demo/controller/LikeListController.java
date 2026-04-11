package com.bank.demo.controller;

import com.bank.demo.model.dto.LikeListRequest;
import com.bank.demo.model.dto.LikeListResponse;
import com.bank.demo.service.LikeListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeListController {

    private final LikeListService likeListService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> add(@Valid @RequestBody LikeListRequest request) {
        Long sn = likeListService.add(request);
        Map<String, Object> result = new HashMap<>();
        result.put("sn", sn);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    public ResponseEntity<List<LikeListResponse>> getAll() {
        return ResponseEntity.ok(likeListService.getAll());
    }

    @PutMapping("/{sn}")
    public ResponseEntity<Void> update(@PathVariable Long sn,
                                        @Valid @RequestBody LikeListRequest request) {
        likeListService.update(sn, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{sn}")
    public ResponseEntity<Void> delete(@PathVariable Long sn) {
        likeListService.delete(sn);
        return ResponseEntity.noContent().build();
    }
}
