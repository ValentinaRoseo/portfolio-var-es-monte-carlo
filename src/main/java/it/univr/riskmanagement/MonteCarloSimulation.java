package it.univr.riskmanagement;

import java.time.LocalDate;
import java.util.Arrays;

import org.apache.commons.math3.distribution.NormalDistribution;
import org.apache.commons.math3.random.JDKRandomGenerator;

/*
 * This class computes Monte Carlo VaR and ES for the portfolio.
 * Model assumption: portfolio log-returns follow a normal distribution N(mu, sigma),
 * where mu and sigma are estimated historically on the rolling window.
 * Monte Carlo VaR and ES are obtained by applying the historical estimators to the simulated data.
 */
public class MonteCarloSimulation {

    // Number of Monte Carlo simulations. Set externally in Tests before use.
    public static int S_SIMULATIONS;

    /*
     * Simulate s portfolio log-returns from a normal distribution.
     * @param data: Array of historical portfolio returns.
     * @return simulated: Array of s simulated portfolio returns.
     */
    public static double[] simulate(double[] data) {
        NormalDistribution normal = new NormalDistribution();

        // Estimate mu and sigma 
        double mu = Arrays.stream(data).average().getAsDouble();
        double sigmaSq = Arrays.stream(data).map(x -> Math.pow(x - mu, 2)).average().getAsDouble();
        double sigma = Math.sqrt(sigmaSq);

        /* 
         * Simulate s pseudorandom numbers u_1, ..., u_s from Uniform(0,1)
         * and apply the Fundamental Theorem of Random Simulation:
         * z_i^sim = q_{u_i}^+(X) = mu + Phi^{-1}(u_i) * sigma
         */
        JDKRandomGenerator rng = new JDKRandomGenerator();
        double[] simulated = new double[S_SIMULATIONS];

        /* For each simulation, draw a random number from a uniform distribution
         * and transform it into a simulated return using the inverse 
         * Cumulative Distribution Function (CDF) of the normal distribution.
         */
        for (int i = 0; i < S_SIMULATIONS; i++) {
            double u = rng.nextDouble();
            simulated[i] = mu + normal.inverseCumulativeProbability(u) * sigma;
        }

        return simulated;
    }
	
    /*
     * Compute Monte Carlo VaR at level alpha.
     * VaR_alpha^MC = VaR_alpha^hist(x_1^sim, ..., x_s^sim)
     * @param data: Array of historical portfolio returns.
     * @param alpha: Confidence level.
     * @return monteCarloVaR: Monte Carlo VaR.
     */
    public static double computeMonteCarloVaR(double[] data, double alpha) {
        // Simulate s returns from the calibrated normal distribution
        double[] simulated = simulate(data);

        // Apply historical VaR estimator to the simulated data
        double monteCarloVaR = RiskMeasures.computeHistoricalVaR(simulated, alpha);
        
        return monteCarloVaR;
    }

    /*
     * Compute Monte Carlo ES at level alpha.
     * ES_alpha^MC = ES_alpha^hist(x_1^sim, ..., x_s^sim)
     * @param data: Array of historical portfolio returns.
     * @param alpha: Confidence level.
     * @return monteCarloES: Monte Carlo ES.
     */
    public static double computeMonteCarloES(double[] data, double alpha) {
        // Simulate s returns from the calibrated normal distribution
        double[] simulated = simulate(data);

        // Apply historical ES estimator to the simulated data
        double monteCarloES = RiskMeasures.computeHistoricalES(simulated, alpha);
        
        return monteCarloES;
    }
   
    /*
   	* Iterate the calculation of Monte Carlo VaR along a rolling time window.
   	* @param data: Array of historical portfolio returns.
   	* @param alpha: Confidence level.
   	* @param windowLength: Length of the time window corresponding to the estimation sample.	
   	* @return monteCarloVaRSeries: Array of rolling VaR estimates. 
   	*/
    public static double[] iterateMonteCarloVaR(double[] data, double alpha, int windowLength)
            throws IllegalArgumentException {
        // Check if the window length is valid for the given dataset
        if (windowLength >= data.length) {
            throw new IllegalArgumentException("Window length must be smaller than data length.");
        }

        // Number of estimates to compute
        int nEstimates = data.length - windowLength;
        double[] monteCarloVaRSeries = new double[nEstimates];

        //Rolling window loop: extracts a sub-array and computes VaR for each step
        for (int i = 0; i < nEstimates; i++) {
            double[] window = Arrays.copyOfRange(data, i, i + windowLength);
            monteCarloVaRSeries[i] = computeMonteCarloVaR(window, alpha);
        }

        return monteCarloVaRSeries;
    }

    /*
	* Iterate the calculation of Monte Carlo ES along a rolling time window.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
    * @return monteCarloESSeries: Array of rolling Monte Carlo ES estimates.
    */
    public static double[] iterateMonteCarloES(double[] data, double alpha, int windowLength)
            throws IllegalArgumentException {
        // Check if the window length is valid for the given dataset
        if (windowLength >= data.length) {
            throw new IllegalArgumentException("Window length must be smaller than data length.");
        }

        // Number of estimates to compute
        int nEstimates = data.length - windowLength;
        double[] monteCarloESSeries = new double[nEstimates];

        //Rolling window loop: extracts a sub-array and computes ES for each step
        for (int i = 0; i < nEstimates; i++) {
            double[] window = Arrays.copyOfRange(data, i, i + windowLength);
            monteCarloESSeries[i] = computeMonteCarloES(window, alpha);
        }

        return monteCarloESSeries;
    }
    
    /*
	* Plots the rolling Monte Carlo VaR series.
	* @param dates: Array of dates corresponding to the price observations.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
	* @throws IllegalArgumentException: if the window length is not valid.
	*/
    public static void plotIterateMonteCarloVaR(LocalDate[] dates, double[] data, double alpha, int windowLength) throws IllegalArgumentException {
        
    	// Generate the rolling Monte Carlo VaR series
        double[] monteCarloVaRSeries = iterateMonteCarloVaR(data, alpha, windowLength);

        //Match the VaR value with the actual day the risk refers to.
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        DataCollectionAndPlotting.plotData(datesToPlot, monteCarloVaRSeries, "Monte Carlo VaR (alpha=" + alpha + ")");
    }

    /*
	* Plots the rolling Monte Carlo ES series.
	* @param dates: Array of dates corresponding to the price observations.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
	* @throws IllegalArgumentException: if the window length is not valid.
	*/
    public static void plotIterateMonteCarloES(LocalDate[] dates, double[] data, double alpha, int windowLength) throws IllegalArgumentException {
        
    	// Generate the rolling Monte Carlo ES series
        double[] monteCarloESSeries = iterateMonteCarloES(data, alpha, windowLength);

        //Match the ES value with the actual day the risk refers to.
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        DataCollectionAndPlotting.plotData(datesToPlot, monteCarloESSeries, "Monte Carlo ES (alpha=" + alpha + ")");
    }
}

   