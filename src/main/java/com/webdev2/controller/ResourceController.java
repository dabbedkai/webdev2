package com.webdev2.controller;

import com.webdev2.dto.CreateResourceRequest;
import com.webdev2.dto.ResourceResponseDTO;
import com.webdev2.dto.UpdateResourceRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final List<ResourceResponseDTO> resourceList = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong(1);

    @GetMapping
    public ResponseEntity<List<ResourceResponseDTO>> getAllResources() {
        return new ResponseEntity<>(resourceList, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResourceResponseDTO> getResourceById(@PathVariable Long id) {
        Optional<ResourceResponseDTO> resource = resourceList.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();

        return resource.map(res -> new ResponseEntity<>(res, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<ResourceResponseDTO> createResource(@Valid @RequestBody CreateResourceRequest request) {
        Long id = counter.getAndIncrement();
        ResourceResponseDTO newResource = new ResourceResponseDTO(id, request.getName(), request.getDescription());
        resourceList.add(newResource);
        return new ResponseEntity<>(newResource, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResourceResponseDTO> updateResource(@PathVariable Long id, @Valid @RequestBody UpdateResourceRequest request) {
        Optional<ResourceResponseDTO> optionalResource = resourceList.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();

        if (optionalResource.isPresent()) {
            ResourceResponseDTO resource = optionalResource.get();
            resource.setName(request.getName());
            resource.setDescription(request.getDescription());
            return new ResponseEntity<>(resource, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ResourceResponseDTO> patchResource(@PathVariable Long id, @RequestBody UpdateResourceRequest request) {
        Optional<ResourceResponseDTO> optionalResource = resourceList.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();

        if (optionalResource.isPresent()) {
            ResourceResponseDTO resource = optionalResource.get();
            if (request.getName() != null) {
                resource.setName(request.getName());
            }
            if (request.getDescription() != null) {
                resource.setDescription(request.getDescription());
            }
            return new ResponseEntity<>(resource, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(@PathVariable Long id) {
        boolean removed = resourceList.removeIf(r -> r.getId().equals(id));
        if (removed) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
