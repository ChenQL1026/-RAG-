package com.ragflow4j.server.controller;

import com.ragflow4j.server.entity.Knowledge;
import com.ragflow4j.server.entity.User;
import com.ragflow4j.server.service.KnowledgeService;
import com.ragflow4j.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 知识库管理控制器
 * 提供知识库元信息的RESTful API接口
 */
@RestController
@RequestMapping("/knowledges")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;
    private final UserService userService;
    
    @Autowired
    public KnowledgeController(KnowledgeService knowledgeService, UserService userService) {
        this.knowledgeService = knowledgeService;
        this.userService = userService;
    }
    
    @PostMapping
    public ResponseEntity<Knowledge> createKnowledge(
            @Valid @RequestBody Knowledge knowledge,
            @RequestParam Long ownerId) {
        Optional<User> owner = userService.findById(ownerId);
        if (!owner.isPresent()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        knowledge.setOwner(owner.get());
        knowledge.setCreatedBy(owner.get());
        Knowledge savedKnowledge = knowledgeService.saveKnowledge(knowledge);
        return new ResponseEntity<>(savedKnowledge, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Knowledge> getKnowledgeById(
            @PathVariable Long id) {
        return knowledgeService.findKnowledgeById(id)
                .map(knowledge -> new ResponseEntity<>(knowledge, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    @GetMapping
    public ResponseEntity<Page<Knowledge>> getAllKnowledges(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Knowledge> knowledgeBases = knowledgeService.getAllKnowledges(pageRequest);
        return new ResponseEntity<>(knowledgeBases, HttpStatus.OK);
    }
    
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Knowledge>> getKnowledgesByType(
            @PathVariable String type) {
        List<Knowledge> knowledgeBases = knowledgeService.findKnowledgesByType(type);
        return new ResponseEntity<>(knowledgeBases, HttpStatus.OK);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Knowledge>> searchKnowledgesByName(
            @RequestParam String keyword) {
        List<Knowledge> knowledgeBases = knowledgeService.searchKnowledgesByName(keyword);
        return new ResponseEntity<>(knowledgeBases, HttpStatus.OK);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Knowledge>> getKnowledgesByOwner(
            @PathVariable Long userId) {
        Optional<User> user = userService.findById(userId);
        if (!user.isPresent()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        List<Knowledge> knowledgeBases = knowledgeService.findKnowledgesByOwner(user.get());
        return new ResponseEntity<>(knowledgeBases, HttpStatus.OK);
    }
    
    @GetMapping("/accessible/{userId}")
    public ResponseEntity<List<Knowledge>> getAccessibleKnowledges(
            @PathVariable Long userId) {
        Optional<User> user = userService.findById(userId);
        if (!user.isPresent()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        List<Knowledge> knowledgeBases = knowledgeService.findKnowledgesByAuthorizedUser(user.get());
        return new ResponseEntity<>(knowledgeBases, HttpStatus.OK);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Knowledge> updateKnowledge(
            @PathVariable Long id,
            @Valid @RequestBody Knowledge knowledge) {
        try {
            Knowledge updatedKnowledge = knowledgeService.updateKnowledge(id, knowledge);
            return new ResponseEntity<>(updatedKnowledge, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKnowledge(
            @PathVariable Long id) {
        knowledgeService.deleteKnowledge(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    @PostMapping("/{knowledgeId}/authorize/{userId}")
    public ResponseEntity<Void> authorizeUser(
            @PathVariable Long knowledgeId,
            @PathVariable Long userId) {
        try {
            knowledgeService.authorizeUser(knowledgeId, userId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
    
    @DeleteMapping("/{knowledgeId}/authorize/{userId}")
    public ResponseEntity<Void> revokeUserAuthorization(
            @PathVariable Long knowledgeId,
            @PathVariable Long userId) {
        try {
            knowledgeService.revokeUserAuthorization(knowledgeId, userId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}
