package com.crisisgrid.resources.controller;

import com.crisisgrid.resources.dto.CreateResourceRequest;
import com.crisisgrid.resources.dto.ResourceResponse;
import com.crisisgrid.resources.dto.UpdateResourceLocationRequest;
import com.crisisgrid.resources.dto.UpdateResourceStatusRequest;
import com.crisisgrid.resources.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceResponse registerResource(
            @Valid @RequestBody CreateResourceRequest request
    ) {
        return resourceService.registerResource(request);
    }

    @GetMapping
    public List<ResourceResponse> getAllResources() {
        return resourceService.getAllResources();
    }

    @GetMapping("/{id}")
    public ResourceResponse getResourceById(@PathVariable UUID id) {
        return resourceService.getResourceById(id);
    }

    @PatchMapping("/{id}/status")
    public ResourceResponse updateResourceStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateResourceStatusRequest request
    ) {
        return resourceService.updateResourceStatus(id, request.status());
    }

    @PatchMapping("/{id}/location")
    public ResourceResponse updateResourceLocation(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateResourceLocationRequest request
    ) {
        return resourceService.updateResourceLocation(
                id,
                request.latitude(),
                request.longitude()
        );
    }
}