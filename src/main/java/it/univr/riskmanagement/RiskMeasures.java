package it.univr.riskmanagement;

import java.time.LocalDate;
import java.util.Arrays;

import org.apache.commons.math3.distribution.NormalDistribution;

/*
* This class contains the risk measures of interest
*/

public class RiskMeasures {

	/*
	* Define historical VaR (profit convention).
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @return historicalVaR: Historical VaR
	*/
	public static double computeHistoricalVaR(double[] data, double alpha) {
		
		//Sort the data in ascending order.
		double [] sorted = Arrays.copyOf(data, data.length);
		Arrays.sort(sorted);
		
		//Index corresponding to the alpha quantile.
		int index = (int) Math.floor(alpha*sorted.length);
		
		double historicalVaR = -sorted[index];
		
		return historicalVaR;
	}

	/*
	* Define historical ES (profit convention).
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @return historicalES: Historical ES 
	*/
	public static double computeHistoricalES(double[] data, double alpha) {
		
		//Sort the data in ascending order.
		double [] sorted = Arrays.copyOf(data, data.length);
		Arrays.sort(sorted);
		
		//Index corresponding to the alpha quantile.
		int index = (int) Math.floor(alpha*sorted.length);
		
		double sum = 0;
		for(int i = 0; i<index; i++) {
			sum += sorted [i];
		}
		
		//term1: Average contribution of the observation strictly within the alpha tail.
		double term1 = (1.0/(sorted.length * alpha))*sum;
		
		//term2: Fractional adjustment
		double term2 = (1.0/alpha) * (alpha - (double) index/sorted.length)*sorted[index];
		
		double historicalES = - (term1+term2);
		
		return historicalES;
	}

	/*
	* Iterate the calculation of historical VaR along a rolling time window.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: length of the time window corresponding to the estimation sample.	
	* @return historicaVaRSeries: Array of rolling VaR estimates. 
	*/
	public static double[] iterateHistoricalVaR(double[] data, double alpha, int windowLength) throws  IllegalArgumentException{
        
		//Check if the window length is valid for the given dataset
		if(windowLength>=data.length) {throw new IllegalArgumentException("Window length must be smaller than data length");
		}
		
		//Number of estimates to compute
		int nEstimates = data.length - windowLength;
		double [] historicalVaRSeries = new double [nEstimates];
		
		//Rolling window loop: extracts a sub-array and computes VaR for each step
		for (int i = 0; i<nEstimates; i++) {
			double [] window = Arrays.copyOfRange(data, i, i+windowLength);
			historicalVaRSeries[i]= computeHistoricalVaR(window, alpha);
		}
		
		return historicalVaRSeries;
	}	
	
	/*
	* Iterate the calculation of historical ES along a rolling time window.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: length of the time window corresponding to the estimation sample.
	* @return HistoricalESSeries: Array of rolling ES estimates. 
	*/
	public static double[] iterateHistoricalES(double[] data, double alpha, int windowLength) throws  IllegalArgumentException{
		
		//Check if the window length is valid for the given dataset
		if(windowLength>=data.length) {throw new IllegalArgumentException("Window length must be smaller than data length");
		}  
		
		//Number of estimates to compute
		int nEstimates = data.length - windowLength;
		double [] historicalESSeries = new double [nEstimates];
		
		//Rolling window loop: extracts a sub-array and computes VaR for each step
		for (int i = 0; i<nEstimates; i++) {
			double [] window = Arrays.copyOfRange(data, i, i+windowLength);
			historicalESSeries[i]= computeHistoricalES(window, alpha);
		}
		
		return historicalESSeries;
	}
	
	/*
	* Plots the rolling historical VaR series.
	* @param dates: Array of dates corresponding to the price observations.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
	* @throws IllegalArgumentException: if the window length is not valid. 
	*/
	public static void plotIterateHistoricalVaR(LocalDate[] dates, double[] data, double alpha, int windowLength) throws  IllegalArgumentException{
		
		//Generate the rolling VaR series.
		double []historicalVaRSeries = iterateHistoricalVaR(data, alpha, windowLength);
		
		//Match the VaR value with the actual day the risk refers to.
		LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
		DataCollectionAndPlotting.plotData(datesToPlot, historicalVaRSeries, "Historical VaR (alpha=" + alpha + ")");
    }
	
	/*
	* Plots the rolling historical ES series.
	* @param dates: Array of dates corresponding to the price observations.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
	* @throws IllegalArgumentException: if the window length is not valid. 
	*/
	public static void plotIterateHistoricalES(LocalDate[] dates, double[] data, double alpha, int windowLength) throws  IllegalArgumentException{
		
		//Generate the rolling ES series.
		double[] historicalESSeries = iterateHistoricalES(data, alpha, windowLength);

		//Match the ES value with the actual day the risk refers to.
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        DataCollectionAndPlotting.plotData(datesToPlot, historicalESSeries, "Historical ES (alpha=" + alpha + ")");
    }

	
	
	/*
	 * Compute normal VaR at level alpha
	 * @param data: Array of historical portfolio returns.
	 * @param alpha: Confidence level.
	 * @return normalVaR: Normal VaR.
	 */
    public static double computeNormalVaR(double[] data, double alpha) {
        NormalDistribution normal = new NormalDistribution();

        // Historical mean
        double mean = Arrays.stream(data).average().getAsDouble();

        // Historical variance and standard deviation
        double variance = Arrays.stream(data).map(x -> Math.pow(x - mean, 2)).average().getAsDouble();
        double std = Math.sqrt(variance);

        //Quantile of the standard normal at level alpha
        double quantile = normal.inverseCumulativeProbability(alpha);
        
        double normalVaR = -mean - quantile * std;

        return normalVaR;
    }
    
    /*
     * Compute normal ES at level alpha.
     * @param data: Array of historical portfolio returns.
	 * @param alpha: Confidence level.
	 * @return normalES: Normal ES.
     */
    public static double computeNormalES(double[] data, double alpha) {
        NormalDistribution normal = new NormalDistribution();

        // Historical mean
        double mean = Arrays.stream(data).average().getAsDouble();

        // Historical variance and standard deviation
        double variance = Arrays.stream(data).map(x -> Math.pow(x - mean, 2)).average().getAsDouble();
        double std = Math.sqrt(variance);

        // Quantile of the standard normal at level alpha
        double quantile = normal.inverseCumulativeProbability(alpha);

        // Density of the standard normal evaluated at the quantile level
        double density = normal.density(quantile);

        double normalES = -mean + (density / alpha) * std;
        
        return normalES;
    }	
    
    /*
	* Iterate the calculation of normal VaR along a rolling time window.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.	
	* @return normalVaRSeries: Array of rolling VaR estimates. 
	*/
    public static double[] iterateNormalVaR(double[] data, double alpha, int windowLength) throws IllegalArgumentException {
       
    	//Check if the window length is valid for the given dataset
    	if (windowLength >= data.length) {throw new IllegalArgumentException("Window length must be smaller than data length");
        }

    	//Number of estimates to compute
        int nEstimates = data.length - windowLength;
        double[] normalVaRSeries = new double[nEstimates];

      //Rolling window loop: extracts a sub-array and computes VaR for each step
        for (int i = 0; i < nEstimates; i++) {
            double[] window = Arrays.copyOfRange(data, i, i + windowLength);
            normalVaRSeries[i] = computeNormalVaR(window, alpha);
        }
        return normalVaRSeries;
    }
    
    /*
	* Iterate the calculation of normal ES along a rolling time window.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
	* @return normalESSeries: Array of rolling ES estimates. 
	*/
	public static double[] iterateNormalES(double[] data, double alpha, int windowLength) throws  IllegalArgumentException{
		
		//Check if the window length is valid for the given dataset
		if(windowLength>=data.length) {throw new IllegalArgumentException("Window length must be smaller than data length");
		}  
		
		//Number of estimates to compute
		int nEstimates = data.length - windowLength;
		double [] normalESSeries = new double [nEstimates];
		
		//Rolling window loop: extracts a sub-array and computes ES for each step
		for (int i = 0; i<nEstimates; i++) {
			double [] window = Arrays.copyOfRange(data, i, i+windowLength);
			normalESSeries[i]= computeNormalES(window, alpha);
		}
		
		return normalESSeries;
	}
    
	/*
	* Plots the rolling normal VaR series.
	* @param dates: Array of dates corresponding to the price observations.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
	* @throws IllegalArgumentException: if the window length is not valid.
	*/
	public static void plotIterateNormalVaR(LocalDate[] dates, double[] data, double alpha, int windowLength) throws  IllegalArgumentException{
		
		//Generate the rolling VaR series.
		double []normalVaRSeries = iterateNormalVaR(data, alpha, windowLength);
		
		//Match the VaR value with the actual day the risk refers to.
		LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
		DataCollectionAndPlotting.plotData(datesToPlot, normalVaRSeries, "Normal VaR (alpha=" + alpha + ")");
    }
	
	/*
	* Plots the rolling normal ES series.
	* @param dates: Array of dates corresponding to the price observations.
	* @param data: Array of historical portfolio returns.
	* @param alpha: Confidence level.
	* @param windowLength: Length of the time window corresponding to the estimation sample.
	* @throws IllegalArgumentException: if the window length is not valid.
	*/
	public static void plotIterateNormalES(LocalDate[] dates, double[] data, double alpha, int windowLength) throws  IllegalArgumentException{
		
		//Generate the rolling ES series.
		double[] normalESSeries = iterateNormalES(data, alpha, windowLength);

		//Match the ES value with the actual day the risk refers to.
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        DataCollectionAndPlotting.plotData(datesToPlot, normalESSeries, "Normal ES (alpha=" + alpha + ")");
    }

}
