package com.salesdash;

import com.salesdash.util.LinearRegression;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LinearRegressionTest {

    @Test
    void fitsPerfectLine() {
        LinearRegression lr = new LinearRegression(new double[]{0, 1, 2, 3}, new double[]{5, 7, 9, 11});
        assertEquals(2.0, lr.getSlope(), 1e-9);
        assertEquals(5.0, lr.getIntercept(), 1e-9);
        assertEquals(1.0, lr.getRSquared(), 1e-9);
        assertEquals(15.0, lr.predict(5), 1e-9);
    }
}
