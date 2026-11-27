package it.univr.riskmanagement;

import java.io.IOException;
import java.util.Arrays;

import java.time.LocalDate;


/*
* This class takes the output of DataCollectionAndPlotting to compute portfolio returns
* and produce the corresponding time series.
* 
* We chose Intesa San Paolo and Kering because they operate in structurally different 
* sectors (banking and luxury goods respectively) responding to different economic drivers.
* Intesa San Paolo asset value depends on interest rates and credit quality while
* the Kering one reflects high-end consumer demand, in particular in the Chinese market. 
* The year 2024 is a clear example: while Intesa San Paolo increased its asset value 
* thanks to historically high interest margins, Kering lost around half of its market 
* capitalization due to the slowdown in luxury spending in Asia.
* The two stocks tend to move together only during extreme macroeconomic shocks.
* This makes them a natural choice for a low-correlation portfolio. 
*/
public class DataManagement {
	
	/*
	* Use the methods in DataCollectionAndPlotting to inizialize the vectors containing prices and dates.
	* @array pricesAsset1: prices of asset 1 (Intesa San Paolo)
	* @array pricesAsset2: prices of asset 2 (Kering)
	* @array dates: corresponding dates
	*/
	private double[] pricesAsset1;
	private double[] pricesAsset2;
	private LocalDate[] dates;
	
	public DataManagement() throws IOException {
		//Historical prices for Asset 1 (Intesa San Paolo) from Excel
		pricesAsset1 = DataCollectionAndPlotting.getHistoricalPricesStock1(); 
		//Historical prices for Asset 2 (Kering) from Excel
		pricesAsset2 = DataCollectionAndPlotting.getHistoricalPricesStock2();
		//Load corresponding dates
		dates = DataCollectionAndPlotting.getDates();
	}
	
	/*
	* Compute portfolio returns.
	* @param budget1: capital to invest in asset 1
	* @param budget2: capital to invest in asset 2
	*/
	public double[] getPortfolioReturns(double budget1, double budget2) {
		//Number of price observation
		int n = pricesAsset1.length; //equivalent to pricesAsset2.length
		
		//Array of n-1 log returns
		double [] portfolioReturns = new double [n-1];
		
		// Compute portoflio weights
		double totalBudget = budget1 + budget2;
		double weight1 = budget1/totalBudget;
		double weight2 = budget2/totalBudget;
		
		
		for (int i = 1; i < n; i++) {
			//Log returns of Asset 1
			double return1 = Math.log(pricesAsset1[i]/pricesAsset1 [i-1]);
			
			//Log returns of Asset2
			double return2 = Math.log(pricesAsset2[i]/pricesAsset2 [i-1]);
			
			/*
			 * Portfolio returns computed as a weighted average of individual log returns. 
			 * This is an approximation, but for daily returns it is accurate 
			 * since daily price changes are small. 
			 */
			portfolioReturns [i-1] = weight1*return1 + weight2*return2;
			
		}
		
		return portfolioReturns;

	}
	
	/*
	* Produce plots.
	*/
	public void plotPricesAsset1() throws IOException {
		DataCollectionAndPlotting.plotData(dates, pricesAsset1, "Prices Asset 1");
	}
	
	public void plotPricesAsset2() throws IOException {
		DataCollectionAndPlotting.plotData(dates, pricesAsset2, "Prices Asset 2");
	}
	
	public double[] plotPortfolioReturns(double budget1, double budget2) throws IOException {
		//Compute portfolio log returns using the allocated budgets
		double[] returns = getPortfolioReturns(budget1, budget2);
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, 1, dates.length);
		DataCollectionAndPlotting.plotData(datesToPlot, returns, "Portfolio Returns");
		return returns;
	}

}
