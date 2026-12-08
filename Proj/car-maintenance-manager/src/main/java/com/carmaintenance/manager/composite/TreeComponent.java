
package com.carmaintenance.manager.composite;

import java.math.BigDecimal;
import java.util.List;

public interface TreeComponent {

    String getName();

    String getType();

    BigDecimal getTotalCost();

    int getRecordCount();

    List<TreeComponent> getChildren();
}
