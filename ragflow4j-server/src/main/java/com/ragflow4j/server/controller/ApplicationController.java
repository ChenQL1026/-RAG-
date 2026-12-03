package com.ragflow4j.server.controller;

import com.ragflow4j.server.dto.ApplicationDTO;
import com.ragflow4j.server.entity.Application;
import com.ragflow4j.server.entity.Knowledge;
import com.ragflow4j.server.entity.Skill;
import com.ragflow4j.server.entity.Workflow;
import com.ragflow4j.server.service.ApplicationService;
import com.ragflow4j.server.service.KnowledgeService;
import com.ragflow4j.server.service.SkillService;
import com.ragflow4j.server.service.WorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;

/**
 * 应用管理控制器
 * 提供应用的RESTful API接口
 */
@RestController
@RequestMapping("/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final KnowledgeService knowledgeService;
    private final SkillService skillService;
    private final WorkflowService workflowService;

    @Autowired
    public ApplicationController(ApplicationService applicationService,
                               KnowledgeService knowledgeService,
                               SkillService skillService,
                               WorkflowService workflowService) {
        this.applicationService = applicationService;
        this.knowledgeService = knowledgeService;
        this.skillService = skillService;
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<Application> createApplication(
            @Valid @RequestBody ApplicationDTO dto,
            @RequestParam Long userId) {
        Application savedApplication = applicationService.createApplication(dto, userId);
        return new ResponseEntity<>(savedApplication, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplicationById(
            @PathVariable Long id) {
        try {
            Application application = applicationService.getApplication(id);
            return new ResponseEntity<>(application, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping
    public ResponseEntity<Page<Application>> getAllApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Application> applications = applicationService.getAllApplications(pageRequest);
        return new ResponseEntity<>(applications, HttpStatus.OK);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Application>> getApplicationsByType(
            @PathVariable String type) {
        List<Application> applications = applicationService.findApplicationsByType(type);
        return new ResponseEntity<>(applications, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Application>> searchApplicationsByName(
            @RequestParam String keyword) {
        List<Application> applications = applicationService.searchApplicationsByName(keyword);
        return new ResponseEntity<>(applications, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Application> updateApplication(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationDTO dto,
            @RequestParam Long userId) {
        try {
            Application updatedApplication = applicationService.updateApplication(id, dto, userId);
            return new ResponseEntity<>(updatedApplication, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long id) {
        applicationService.deleteApplication(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/{applicationId}/knowledges/{knowledgeId}")
    public ResponseEntity<Void> addKnowledge(
            @PathVariable Long applicationId,
            @PathVariable Long knowledgeId) {
        try {
            applicationService.addKnowledgeBaseToApplication(applicationId, knowledgeId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{applicationId}/knowledges/{knowledgeId}")
    public ResponseEntity<Void> removeKnowledge(
            @PathVariable Long applicationId,
            @PathVariable Long knowledgeId) {
        try {
            applicationService.removeKnowledgeBaseFromApplication(applicationId, knowledgeId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/{applicationId}/skills/{skillId}")
    public ResponseEntity<Void> addSkill(
            @PathVariable Long applicationId,
            @PathVariable Long skillId) {
        try {
            applicationService.addSkillToApplication(applicationId, skillId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{applicationId}/skills/{skillId}")
    public ResponseEntity<Void> removeSkill(
            @PathVariable Long applicationId,
            @PathVariable Long skillId) {
        try {
            applicationService.removeSkillFromApplication(applicationId, skillId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/{applicationId}/workflows/{workflowId}")
    public ResponseEntity<Void> addWorkflow(
            @PathVariable Long applicationId,
            @PathVariable Long workflowId) {
        try {
            applicationService.addWorkflowToApplication(applicationId, workflowId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{applicationId}/workflows/{workflowId}")
    public ResponseEntity<Void> removeWorkflow(
            @PathVariable Long applicationId,
            @PathVariable Long workflowId) {
        try {
            applicationService.removeWorkflowFromApplication(applicationId, workflowId);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{applicationId}/knowledges")
    public ResponseEntity<Set<Knowledge>> getKnowledges(
            @PathVariable Long applicationId) {
        try {
            Set<Knowledge> knowledges = applicationService.getKnowledges(applicationId);
            return new ResponseEntity<>(knowledges, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{applicationId}/skills")
    public ResponseEntity<Set<Skill>> getSkills(
            @PathVariable Long applicationId) {
        try {
            Set<Skill> skills = applicationService.getSkills(applicationId);
            return new ResponseEntity<>(skills, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{applicationId}/workflows")
    public ResponseEntity<Set<Workflow>> getWorkflows(
            @PathVariable Long applicationId) {
        try {
            Set<Workflow> workflows = applicationService.getWorkflows(applicationId);
            return new ResponseEntity<>(workflows, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
