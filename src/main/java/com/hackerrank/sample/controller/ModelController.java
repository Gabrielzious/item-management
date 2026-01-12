package com.hackerrank.sample.controller;

import com.hackerrank.sample.model.Model;
import com.hackerrank.sample.service.ModelService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Sample controller representing a simplified domain used for the challenge.
 * <p>
 * This controller exposes basic endpoints that are backed by a service layer
 * and can be evolved incrementally.
 */
@RestController
@RequestMapping
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    /**
     * Root endpoint used as a simple health check.
     *
     * @return default application message
     */
    @GetMapping("/")
    public String home() {
        return "Default Java 21 Project Home Page";
    }

    /**
     * Creates a new model.
     *
     * @param model request payload representing the model
     */
    @PostMapping(value = "/model", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void createNewModel(@RequestBody @Valid Model model) {
        modelService.createModel(model);
    }

    /**
     * Deletes all stored models.
     */
    @DeleteMapping("/erase")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllModels() {
        modelService.deleteAllModels();
    }

    /**
     * Deletes a model by its identifier.
     *
     * @param id unique identifier of the model
     */
    @DeleteMapping("/model/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteModelById(@PathVariable Long id) {
        modelService.deleteModelById(id);
    }

    /**
     * Retrieves all models.
     *
     * @return list of models
     */
    @GetMapping("/model")
    @ResponseStatus(HttpStatus.OK)
    public List<Model> getAllModels() {
        return modelService.getAllModels();
    }

    /**
     * Retrieves a model by its identifier.
     *
     * @param id unique identifier of the model
     * @return the requested model
     */
    @GetMapping("/model/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Model getModelById(@PathVariable Long id) {
        return modelService.getModelById(id);
    }
}
