
package com.carmaintenance.manager.controller;

import com.carmaintenance.manager.composite.TreeComponent;
import com.carmaintenance.manager.service.TreeService;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/tree")
public class TreeController {

    private final TreeService treeService;

    public TreeController(TreeService treeService) {
        this.treeService = treeService;
    }

    @GetMapping
    public TreeComponent getFullTree() {
        return treeService.getFullTree();
    }

    @GetMapping("/car/{carId}")
    public TreeComponent getCarTree(
            @PathVariable Long carId) {

        return treeService.getCarTree(carId);
    }

    @GetMapping("/summary")
    public Map<String, Object> getFullSummary() {

        TreeComponent tree = treeService.getFullTree();

        return buildSummary(tree);
    }

    @GetMapping("/car/{carId}/summary")
    public Map<String, Object> getCarSummary(
            @PathVariable Long carId) {

        TreeComponent tree = treeService.getCarTree(carId);

        return buildSummary(tree);
    }

    private Map<String, Object> buildSummary(
            TreeComponent tree) {

        Map<String, Object> summary =
                new LinkedHashMap<>();

        summary.put("name", tree.getName());
        summary.put("type", tree.getType());
        summary.put("totalCost", tree.getTotalCost());
        summary.put("recordCount", tree.getRecordCount());
        summary.put("childrenCount",
                tree.getChildren().size());

        return summary;
    }
}
