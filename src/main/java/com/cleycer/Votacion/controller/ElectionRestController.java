package com.cleycer.Votacion.controller;

import com.cleycer.Votacion.dto.ElectionRequestDto;
import com.cleycer.Votacion.dto.ElectionResponseDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.model.Election;
import com.cleycer.Votacion.service.ItfElectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/Election")
public class ElectionRestController {

    private final ItfElectionService electionService;

    public ElectionRestController(ItfElectionService electionService) {
        this.electionService = electionService;
    }

    @GetMapping
    public List<ElectionResponseDto> getElections() {
        return electionService.getElections();
    }

    @GetMapping("/{codElection}")
    public ResponseEntity<ElectionResponseDto> searchElection(@PathVariable Long codElection) {
        return ResponseEntity.ok(electionService.searchElectionDto(codElection));
    }

    @PostMapping
    public ResponseEntity<ElectionResponseDto> createElection(
            @Valid @RequestBody ElectionRequestDto electionRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(electionService.createElection(electionRequestDto));
    }

    @PostMapping("/entity")
    public ResponseEntity<Election> createElectionEntity(@RequestBody Election electionData) {
        Election newElection = electionService.createElection(electionData);
        if (newElection == null) {
            throw new BadRequestException("Error creating new Election, verify the data sent");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newElection);
    }

    @PutMapping("/{codElection}")
    public ResponseEntity<ElectionResponseDto> editElection(@PathVariable Long codElection,
            @Valid @RequestBody ElectionRequestDto electionRequestDto) {
        return ResponseEntity.ok(electionService.editElection(codElection, electionRequestDto));
    }

    @PutMapping("/{codElection}/entity")
    public ResponseEntity<Election> editElectionEntity(@PathVariable Long codElection,
            @RequestBody Election electionEditData) {
        Election editElection = electionService.editElection(codElection, electionEditData);
        if (editElection == null) {
            throw new BadRequestException("Error editing this Election");
        }
        return ResponseEntity.ok(editElection);
    }

    @DeleteMapping("/{codElection}")
    public ResponseEntity<String> deleteElection(@PathVariable Long codElection) {
        electionService.deleteElection(codElection);
        return ResponseEntity.ok("Election Deleted");
    }
}
