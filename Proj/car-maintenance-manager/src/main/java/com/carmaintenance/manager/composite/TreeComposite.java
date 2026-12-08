
package com.carmaintenance.manager.composite;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TreeComposite implements TreeComponent {

    private final String name;
    private final String type;

    private final List<TreeComponent> children =
            new ArrayList<>();

    public TreeComposite(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public void add(TreeComponent component) {
        children.add(component);
    }

    public void remove(TreeComponent component) {
        children.remove(component);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public BigDecimal getTotalCost() {

        return children.stream()
                .map(TreeComponent::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public int getRecordCount() {

        return children.stream()
                .mapToInt(TreeComponent::getRecordCount)
                .sum();
    }

    @Override
    public List<TreeComponent> getChildren() {
        return List.copyOf(children);
    }
}
