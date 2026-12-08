package com.webdev2.service;

import com.webdev2.dto.CreateResourceRequest;
import com.webdev2.dto.ResourceResponseDTO;
import com.webdev2.dto.UpdateResourceRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ResourceService {

    private final List<ResourceResponseDTO> fakeDatabase = new ArrayList<>();
    private long idCounter = 1L;

    public List<ResourceResponseDTO> findAll() {
        return fakeDatabase;
    }

    public Optional<ResourceResponseDTO> findById(Long id) {
        return fakeDatabase.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public ResourceResponseDTO create(CreateResourceRequest request) {
        ResourceResponseDTO dto = new ResourceResponseDTO(idCounter++, request.getName(), request.getDescription());
        fakeDatabase.add(dto);
        return dto;
    }

    public Optional<ResourceResponseDTO> update(Long id, UpdateResourceRequest request) {
        Optional<ResourceResponseDTO> existing = findById(id);
        if (existing.isPresent()) {
            ResourceResponseDTO dto = existing.get();
            dto.setName(request.getName());
            dto.setDescription(request.getDescription());
            return Optional.of(dto);
        }
        return Optional.empty();
    }

    public Optional<ResourceResponseDTO> patch(Long id, UpdateResourceRequest request) {
        Optional<ResourceResponseDTO> existing = findById(id);
        if (existing.isPresent()) {
            ResourceResponseDTO dto = existing.get();
            if (request.getName() != null) {
                dto.setName(request.getName());
            }
            if (request.getDescription() != null) {
                dto.setDescription(request.getDescription());
            }
            return Optional.of(dto);
        }
        return Optional.empty();
    }

    public boolean delete(Long id) {
        return fakeDatabase.removeIf(r -> r.getId().equals(id));
    }
}