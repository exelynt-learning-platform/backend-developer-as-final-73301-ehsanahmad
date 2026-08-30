package com.booking.service;

import com.booking.dto.ResourceRequest;
import com.booking.entity.Resource;
import com.booking.exception.NotFoundException;
import com.booking.repository.ResourceRepository;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
public class ResourceService {
	private final ResourceRepository repo;

	public ResourceService(ResourceRepository repo) {
		this.repo = repo;
	}

	public Page<Resource> all(int page, int size, String sort) {
		return repo.findAll(PageRequest.of(page, size, Sort.by(sort == null || sort.isBlank() ? "id" : sort)));
	}

	public Resource get(Long id) {
		return repo.findById(id).orElseThrow(() -> new NotFoundException("Resource not found"));
	}

	public Resource create(ResourceRequest r) {
		return repo.save(Resource.builder().name(r.name()).type(r.type()).description(r.description())
				.available(r.available() == null || r.available()).build());
	}

	public Resource update(Long id, ResourceRequest r) {
		Resource x = get(id);
		x.setName(r.name());
		x.setType(r.type());
		x.setDescription(r.description());
		if (r.available() != null)
			x.setAvailable(r.available());
		return repo.save(x);
	}

	public void delete(Long id) {
		repo.delete(get(id));
	}
}
