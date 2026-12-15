package com.cleycer.Votacion.controller;

import com.cleycer.Votacion.dto.CandidateRequestDto;
import com.cleycer.Votacion.dto.CandidateResponseDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.model.Candidate;
import com.cleycer.Votacion.service.ItfCandidateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/Candidate")
public class CandidateRestController {

    private final ItfCandidateService candidateService;

    public CandidateRestController(ItfCandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public List<CandidateResponseDto> getCandidates() {
        return candidateService.getCandidates();
    }

    @GetMapping("/{codCandidate}")
    public ResponseEntity<CandidateResponseDto> searchCandidate(@PathVariable Long codCandidate) {
        return ResponseEntity.ok(candidateService.searchCandidateDto(codCandidate));
    }

    @PostMapping
    public ResponseEntity<CandidateResponseDto> createCandidate(
            @Valid @RequestBody CandidateRequestDto candidateRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(candidateService.createCandidate(candidateRequestDto));
    }

    @PostMapping("/entity")
    public ResponseEntity<Candidate> createCandidateEntity(@RequestBody Candidate candidateData) {
        Candidate newCandidate = candidateService.createCandidate(candidateData);
        if (newCandidate == null) {
            throw new BadRequestException("Error creating new Candidate, verify the data sent");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newCandidate);
    }

    @PutMapping("/{codCandidate}")
    public ResponseEntity<CandidateResponseDto> editCandidate(@PathVariable Long codCandidate,
            @Valid @RequestBody CandidateRequestDto candidateRequestDto) {
        return ResponseEntity.ok(candidateService.editCandidate(codCandidate, candidateRequestDto));
    }

    @PutMapping("/{codCandidate}/entity")
    public ResponseEntity<Candidate> editCandidateEntity(@PathVariable Long codCandidate,
            @RequestBody Candidate candidateEditData) {
        Candidate editCandidate = candidateService.editCandidate(codCandidate, candidateEditData);
        if (editCandidate == null) {
            throw new BadRequestException("Error editing this Candidate, verify the data sent");
        }
        return ResponseEntity.ok(editCandidate);
    }

    @DeleteMapping("/{codCandidate}")
    public ResponseEntity<String> deleteCandidate(@PathVariable Long codCandidate) {
        candidateService.deleteCandidate(codCandidate);
        return ResponseEntity.ok("Candidate Deleted");
    }
}
