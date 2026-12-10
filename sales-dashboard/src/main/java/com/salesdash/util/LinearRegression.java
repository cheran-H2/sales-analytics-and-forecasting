package com.salesdash.util;

/** Simple ordinary-least-squares linear regression: y = intercept + slope * x. */
public class LinearRegression {

    private final double slope;
    private final double intercept;
    private final double rSquared;

    public LinearRegression(double[] x, double[] y) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("x and y must have the same length");
        }
        if (x.length < 2) {
            throw new IllegalArgumentException("At least two data points are required");
        }
        int n = x.length;
        double meanX = 0, meanY = 0;
        for (int i = 0; i < n; i++) { meanX += x[i]; meanY += y[i]; }
        meanX /= n;
        meanY /= n;

        double sxx = 0, sxy = 0, syy = 0;
        for (int i = 0; i < n; i++) {
            double dx = x[i] - meanX;
            double dy = y[i] - meanY;
            sxx += dx * dx;
            sxy += dx * dy;
            syy += dy * dy;
        }
        if (sxx == 0) {
            throw new IllegalArgumentException("x values must not all be identical");
        }
        this.slope = sxy / sxx;
        this.intercept = meanY - slope * meanX;
        this.rSquared = syy == 0 ? 1.0 : (sxy * sxy) / (sxx * syy);
    }

    public double predict(double x) { return intercept + slope * x; }
    public double getSlope() { return slope; }
    public double getIntercept() { return intercept; }
    public double getRSquared() { return rSquared; }
}
