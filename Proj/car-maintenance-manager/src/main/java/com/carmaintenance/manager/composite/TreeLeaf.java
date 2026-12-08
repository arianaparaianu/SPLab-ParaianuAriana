
package com.carmaintenance.manager.composite;

import java.math.BigDecimal;
import java.util.List;

public class TreeLeaf implements TreeComponent {

    private final String name;
    private final String type;
    private final BigDecimal cost;

    public TreeLeaf(String name,
                    String type,
                    BigDecimal cost) {

        this.name = name;
        this.type = type;
        this.cost = cost != null
                ? cost
                : BigDecimal.ZERO;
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
        return cost;
    }

    @Override
    public int getRecordCount() {
        return 1;
    }

    @Override
    public List<TreeComponent> getChildren() {
        return List.of();
    }
}
