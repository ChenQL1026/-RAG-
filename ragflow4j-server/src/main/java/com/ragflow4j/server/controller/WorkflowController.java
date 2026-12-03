package com.ragflow4j.server.controller;

import com.ragflow4j.server.dto.WorkflowDTO;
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

/**
 * 工作流管理控制器
 * 提供工作流的RESTful API接口
 */
@RestController
@RequestMapping("/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    @Autowired
    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<WorkflowDTO> createWorkflow(
            @Valid @RequestBody WorkflowDTO workflowDTO) {
        WorkflowDTO savedWorkflow = workflowService.createWorkflow(workflowDTO);
        return new ResponseEntity<>(savedWorkflow, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkflowDTO> getWorkflowById(
            @PathVariable Long id) {
        try {
            WorkflowDTO workflow = workflowService.getWorkflow(id);
            return new ResponseEntity<>(workflow, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping
    public ResponseEntity<List<WorkflowDTO>> getAllWorkflows() {
        List<WorkflowDTO> workflows = workflowService.getAllWorkflows();
        return new ResponseEntity<>(workflows, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<WorkflowDTO>> searchWorkflowsByName(
            @RequestParam String keyword) {
        List<WorkflowDTO> workflows = workflowService.searchWorkflowsByName(keyword);
        return new ResponseEntity<>(workflows, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkflowDTO> updateWorkflow(
            @PathVariable Long id,
            @Valid @RequestBody WorkflowDTO workflowDTO) {
        try {
            WorkflowDTO updatedWorkflow = workflowService.updateWorkflow(id, workflowDTO);
            return new ResponseEntity<>(updatedWorkflow, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkflow(
            @PathVariable Long id) {
        workflowService.deleteWorkflow(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
