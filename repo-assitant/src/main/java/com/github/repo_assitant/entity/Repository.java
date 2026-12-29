package com.github.repo_assitant.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "repositories",
    uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "github_repo_id" })
) //[span_0](start_span)[span_0](end_span)[span_1](start_span)[span_1](end_span)
public class Repository {

    @Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
    @Column(name = "user_id", nullable = false) //[span_4](start_span)[span_4](end_span)
    private Long userId; //[span_5](start_span)[span_5](end_span)

    @Column(name = "github_repo_id", nullable = false) //[span_6](start_span)[span_6](end_span)
    private Long githubRepoId; //[span_7](start_span)[span_7](end_span)

    @Column(nullable = false, length = 100) //[span_8](start_span)[span_8](end_span)
    private String owner; //[span_9](start_span)[span_9](end_span)

    @Column(nullable = false, length = 200) //[span_10](start_span)[span_10](end_span)
    private String name; //[span_11](start_span)[span_11](end_span)

    @Column(name = "full_name", nullable = false, length = 300) //[span_12](start_span)[span_12](end_span)
    private String fullName; //[span_13](start_span)[span_13](end_span)

    @Column(name = "is_private", nullable = false) //[span_14](start_span)[span_14](end_span)
    private boolean isPrivate; //[span_15](start_span)[span_15](end_span)

    @Column(name = "default_branch", nullable = false, length = 100) //[span_16](start_span)[span_16](end_span)
    private String defaultBranch; //[span_17](start_span)[span_17](end_span)

    @Column(length = 100) //[span_18](start_span)[span_18](end_span)
    private String language; //[span_19](start_span)[span_19](end_span)

    @Column(name = "html_url", length = 500) //[span_20](start_span)[span_20](end_span)
    private String htmlUrl; //[span_21](start_span)[span_21](end_span)

    @Column(columnDefinition = "TEXT") //[span_22](start_span)[span_22](end_span)
    private String description; //[span_23](start_span)[span_23](end_span)

    @Enumerated(EnumType.STRING) //[span_24](start_span)[span_24](end_span)[span_25](start_span)[span_25](end_span)
    @Column(name = "index_status", nullable = false, length = 20) //[span_26](start_span)[span_26](end_span)[span_27](start_span)[span_27](end_span)
    private IndexStatus indexStatus = IndexStatus.PENDING; //[span_28](start_span)[span_28](end_span)[span_29](start_span)[span_29](end_span)

    @Column(name = "indexed_at") //[span_30](start_span)[span_30](end_span)
    private Instant indexedAt; //[span_31](start_span)[span_31](end_span)

    @Column(name = "chunk_count", nullable = false) //[span_32](start_span)[span_32](end_span)
    private int chunkCount = 0; //[span_33](start_span)[span_33](end_span)

    @Column(name = "files_total", nullable = false) //
    private int filesTotal = 0; //

    @Column(name = "files_processed", nullable = false) //
    private int filesProcessed = 0; //

    @Column(name = "error_message", columnDefinition = "TEXT") //
    private String errorMessage; //

    @Column(name = "created_at", nullable = false, updatable = false) //
    private Instant createdAt; //

    @Column(name = "updated_at", nullable = false) //
    private Instant updatedAt; //

    public Repository() {
    }

    public Repository(
        Long id,
        Long userId,
        Long githubRepoId,
        String owner,
        String name,
        String fullName,
        boolean isPrivate,
        String defaultBranch,
        String language,
        String htmlUrl,
        String description,
        IndexStatus indexStatus,
        Instant indexedAt,
        int chunkCount,
        int filesTotal,
        int filesProcessed,
        String errorMessage,
        Instant createdAt,
        Instant updatedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.githubRepoId = githubRepoId;
        this.owner = owner;
        this.name = name;
        this.fullName = fullName;
        this.isPrivate = isPrivate;
        this.defaultBranch = defaultBranch;
        this.language = language;
        this.htmlUrl = htmlUrl;
        this.description = description;
        this.indexStatus = indexStatus;
        this.indexedAt = indexedAt;
        this.chunkCount = chunkCount;
        this.filesTotal = filesTotal;
        this.filesProcessed = filesProcessed;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (indexStatus == null) {
            indexStatus = IndexStatus.PENDING;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }



    public void setUserId(Long userId){
        this.userId=userId;
    }
    public Long getGithubRepoId() {
        return githubRepoId;
    }

    public void setGithubRepoId(Long githubRepoId) {
        this.githubRepoId = githubRepoId;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public String getDefaultBranch() {
        return defaultBranch;
    }

    public void setDefaultBranch(String defaultBranch) {
        this.defaultBranch = defaultBranch;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getHtmlUrl() {
        return htmlUrl;
    }

    public void setHtmlUrl(String htmlUrl) {
        this.htmlUrl = htmlUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public IndexStatus getIndexStatus() {
        return indexStatus;
    }

    public void setIndexStatus(IndexStatus indexStatus) {
        this.indexStatus = indexStatus;
    }

    public Instant getIndexedAt() {
        return indexedAt;
    }

    public void setIndexedAt(Instant indexedAt) {
        this.indexedAt = indexedAt;
    }

    public int getChunkCount() {
        return chunkCount;
    }

    public void setChunkCount(int chunkCount) {
        this.chunkCount = chunkCount;
    }

    public int getFilesTotal() {
        return filesTotal;
    }

    public void setFilesTotal(int filesTotal) {
        this.filesTotal = filesTotal;
    }

    public int getFilesProcessed() {
        return filesProcessed;
    }

    public void setFilesProcessed(int filesProcessed) {
        this.filesProcessed = filesProcessed;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}