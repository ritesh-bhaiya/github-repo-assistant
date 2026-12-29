package com.github.repo_assitant.services.ai;

import java.util.List;

import com.github.repo_assitant.dto.CitationDto;

public record RetrievedContext(
    List<CitationDto> citations,
    String contextText){
    
}
