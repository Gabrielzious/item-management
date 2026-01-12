package com.hackerrank.sample.service;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.model.Model;
import com.hackerrank.sample.repository.ModelRepository;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Service layer responsible for handling business rules
 * related to {@link Model} operations.
 */
@Service("modelService")
public class ModelServiceImpl implements ModelService {

    private final ModelRepository modelRepository;

    public ModelServiceImpl(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    @Override
    public void deleteAllModels() {
        modelRepository.deleteAllInBatch();
    }

    @Override
    public void deleteModelById(Long id) {
        if (!modelRepository.existsById(id)) {
            throw new NoSuchResourceFoundException("No model with given id found");
        }
        modelRepository.deleteById(id);
    }

    @Override
    public void createModel(Model model) {
        if (modelRepository.existsById(model.getId())) {
            throw new BadResourceRequestException("Model with same id exists");
        }
        modelRepository.save(model);
    }

    @Override
    public Model getModelById(Long id) {
        return modelRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchResourceFoundException("No model with given id found"));
    }

    @Override
    public List<Model> getAllModels() {
        return modelRepository.findAll();
    }
}
