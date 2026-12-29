package com.github.repo_assitant.controller;

import java.util.List;
import java.util.UUID;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.repo_assitant.dto.IndexStatusResponse;
import com.github.repo_assitant.dto.RepositoryResponse;
import com.github.repo_assitant.entity.Repository;
import com.github.repo_assitant.security.CurrentUser;
import com.github.repo_assitant.services.RepoService;
import com.github.repo_assitant.services.indexing.IndexingService;

@RestController
@RequestMapping("api/repos")
public class RepoController {

    private final CurrentUser currentUser;
    private final RepoService repoService;
    private final IndexingService indexingService;
    public RepoController(CurrentUser currentUser,RepoService repoService,IndexingService indexingService){
        this.currentUser=currentUser;
        this.repoService=repoService;
        this.indexingService=indexingService; 
    }

    @GetMapping
public List<RepositoryResponse> list(
        @RequestParam(name = "refresh", defaultValue = "true") boolean refresh
) {
    Long userId = currentUser.require().getId();

    if (refresh) {
        return repoService.syncAndListRepo(userId);
    }

    return repoService.listStored(userId);
}

@GetMapping("/{id}")
public RepositoryResponse get(@PathVariable Long id) {
    Long userId = currentUser.require().getId();
    return RepositoryResponse.from(repoService.requireOwned(id, userId));
}

@PostMapping("/{id}/index")
public ResponseEntity<RepositoryResponse> index(@PathVariable Long id) {
    Long userId = currentUser.require().getId();
    Repository repo = indexingService.startIndexing(id, userId);
    indexingService.indexAsync(id, userId);
return ResponseEntity.status(HttpStatus.ACCEPTED).body(RepositoryResponse.from(repo));}

@GetMapping("/{id}/status")
public IndexStatusResponse status(@PathVariable Long id) {
    Long userId = currentUser.require().getId();
    return repoService.status(id, userId);
}

}
